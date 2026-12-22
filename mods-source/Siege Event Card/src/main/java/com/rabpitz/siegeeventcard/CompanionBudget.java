package com.rabpitz.siegeeventcard;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import java.util.HashSet;
import java.util.Set;

final class CompanionBudget {
    private static final String SKY = "PVEAirRepeller";
    private static final String MINE = "PVEEmeraldGenerator";
    private final CompanionPlayer bot;
    private final CompoundTag brain;
    private final CompanionObjectives.Sites sites;
    private final Set<String> pending = new HashSet<>();
    private final int purse, tier, rankCost;
    private final long now;
    private final String previous;

    CompanionBudget(CompanionPlayer bot, int purse) {
        this.bot = bot;
        this.purse = purse;
        brain = CompanionActions.memory(bot);
        sites = CompanionObjectives.sites(bot.serverLevel());
        tier = brain.getInt("BudgetTier");
        rankCost = brain.getInt("RankCost");
        now = bot.serverLevel().getGameTime();
        previous = brain.getString("ProjectKey");
        for (var player : bot.serverLevel().players()) {
            if (!(player instanceof CompanionPlayer other) || !other.isAlive()) continue;
            var state = CompanionActions.memory(other);
            if (other != bot && state.getLong("ReservationUntil") > now) pending.add(state.getString("ProjectFamily"));
            if (state.getLong("ConstructionUntil") > now) pending.add(state.getString("Constructing"));
            for (var stack : other.getInventory().items) {
                if (!stack.is(Items.ARMOR_STAND)) continue;
                String type = CompanionSupplies.structure(stack);
                if (!type.isEmpty()) pending.add(family(type));
            }
        }
    }

    static void promoted(CompoundTag data, int claimed) {
        clear(data);
        data.putInt("BudgetTier", claimed + 1);
        data.remove("RankCost");
        data.remove("RankName");
        data.remove("ProjectBought");
        data.remove("SkillBought");
        data.remove("FoodBought");
        data.remove("AmmoBought");
        data.remove("ShopAt");
    }

    private static void clear(CompoundTag data) {
        for (String key : new String[]{"ProjectKey","ProjectName","ProjectFamily","ProjectCost","ReservationUntil","Seller","SellerUntil"})
            data.remove(key);
    }

    static String summary(CompanionPlayer bot) {
        var data = CompanionActions.memory(bot);
        int cash = bot.getInventory().countItem(Items.EMERALD) + 9 * bot.getInventory().countItem(Items.EMERALD_BLOCK);
        boolean project = data.contains("ProjectKey");
        int cost = data.getInt(project ? "ProjectCost" : "RankCost");
        if (cost <= 0) return "";
        String name = project ? data.getString("ProjectName") : "Rank " + data.getString("RankName");
        return "Saving / " + name + " / " + cash + " of " + cost + " emeralds";
    }

    private static String family(String type) {
        return type.endsWith("Xbow") ? "PVEXbow" : type;
    }

    private static String group(ItemStack item) {
        String type = CompanionSupplies.structure(item);
        if (!type.isEmpty()) return family(type);
        String contract = CompanionSupplies.contract(item);
        if (!contract.isEmpty()) return contract;
        if (item.isEdible()) return "Food";
        if (item.is(net.minecraft.tags.ItemTags.ARROWS)) return "Ammo";
        return "Supplies";
    }

    private static String key(ItemStack item) {
        var tag = item.getTagElement("EntityTag");
        return tag == null ? item.getDescriptionId() + "/" + item.getHoverName().getString() : tag.getList("Tags", 8).getString(0);
    }

    static int cost(MerchantOffer offer) {
        return CompanionSupplies.currency(offer.getCostA()) + CompanionSupplies.currency(offer.getCostB());
    }

    int score(MerchantOffer offer, int wanted) {
        var item = offer.getResult();
        int price = cost(offer);
        if (wanted <= 0 || price <= 0) return 0;
        String group = group(item);
        if (price <= purse && price <= 32 && (group.equals("Food") && bot.getFoodData().getFoodLevel() <= 14
                || group.equals("Ammo") && bot.getInventory().countItem(Items.ARROW) < 4)
                && (rankCost == 0 || !brain.getBoolean(group + "Bought"))) return 4000 + wanted - price;
        if (rankCost > 0 && purse >= rankCost) return 0;
        int existing = sites.defenses().getOrDefault(group, 0);
        if (pending.contains(group)) return 0;
        if (group.equals("Alliance") && (brain.getLong("BuildingRetry") > now || group.equals(brain.getString("LastProject")))) return 0;
        if (group.equals(SKY)) return existing == 0 && (rankCost == 0 || !brain.getBoolean("ProjectBought")) ? 3000 : 0;
        if (rankCost > 0 && (tier <= 1 || brain.getBoolean("ProjectBought") || price > rankCost * 2 / 3)) return 0;
        if (group.equals(MINE) && existing > 0) return 0;
        if (key(item).equals(previous)) return 2000;
        int variation = Math.floorMod(group.hashCode() ^ bot.getUUID().hashCode() ^ brain.getInt("Orders") * 265443577, 28);
        int score = switch (group) {
            case MINE -> tier <= 3 ? 210 : 118;
            case "PVERecruitCamp", "PVEMortar", "PVEXbow", "PVEArcherTower", "PVEWizardTower", "PVEInfernoTower" -> 120;
            case "Alliance" -> 73;
            case "Recruit" -> 105;
            case "Trap", "Standard" -> 70;
            case "Repair", "Revive" -> 180;
            case "Ammo", "Food", "Supplies" -> item.is(Items.LAPIS_LAZULI) ? 132 : 62 + wanted;
            default -> 95;
        };
        if (group.equals("Recruit") || group.equals("Alliance")) score += Math.floorMod(key(item).hashCode() ^ bot.getUUID().hashCode() ^ brain.getInt("Orders") * 173, 21);
        if (group.equals(brain.getString("LastProject"))) score -= 85;
        if (group.equals(brain.getString("PriorProject"))) score -= 35;
        if (!CompanionSupplies.structure(item).isEmpty()) {
            int level = key(item).matches(".*3_Item") ? 3 : key(item).matches(".*2_Item") ? 2 : 1;
            int desired = group.equals(MINE) && tier <= 2 ? 1 : Math.min(3, Math.max(1, tier - 1));
            score -= 18 * Math.abs(level - desired) + 35 * Math.min(existing, 3);
        }
        return Math.max(1, score + variation);
    }

    void plan(MerchantOffer offer, SiegeCompanions.Bot entry) {
        if (offer == null) { clear(brain); return; }
        var stack = offer.getResult();
        String id = key(stack);
        if (!id.equals(previous)) {
            clear(brain);
            brain.putString("ProjectKey", id);
            brain.putString("ProjectName", stack.getHoverName().getString());
            brain.putString("ProjectFamily", group(stack));
            SiegeCompanions.log(bot, entry, "Saving for " + stack.getHoverName().getString() + " / " + cost(offer) + " emeralds");
        }
        brain.putInt("ProjectCost", cost(offer));
        brain.putLong("ReservationUntil", now + 160);
    }

    void paid(ItemStack item, boolean urgent) {
        String group = group(item);
        if (urgent) {
            brain.putBoolean(group + "Bought", true);
            brain.remove("Seller");
            return;
        }
        brain.putString("PriorProject", brain.getString("LastProject"));
        brain.putString("LastProject", group);
        brain.putBoolean("ProjectBought", true);
        clear(brain);
    }
}
