package com.rabpitz.siegeeventcard;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

final class CompanionSupplies {
    private static final Set<String> STRUCTURES = Set.of("PVERecruitCamp", "PVEMageChapel", "PVECavalryStable", "PVEShieldBarracks",
            "PVEDefenderBastion", "PVEArcherTower", "PVEWizardTower", "PVEHymnSpire", "PVEMortar", "PVEGiantXbow", "PVEFireXbow",
            "PVEIceXbow", "PVEInfernoTower", "PVEAirRepeller", "PVEFieldHospital", "PVEGatewrightWorkshop", "PVESanctuaryLastLight",
            "PVEItemCollector", "PVEEmeraldGenerator", "PVESiegeObservatory", "PVEArcaneBattery",
            "PVESoulAnchorMonolith", "PVEGrandMusterBell");

    private CompanionSupplies() {}

    static boolean manage(CompanionPlayer bot, SiegeCompanions.Bot entry, net.minecraft.server.level.ServerPlayer owner) {
        var inv = bot.getInventory();
        int best = CompanionActions.caster(entry) ? CompanionActions.bestBook(inv) : entry.path.equals("archer") ? bestRanged(inv) : -1;
        if (best < 0) best = bestWeapon(inv);
        if (best >= 0) CompanionActions.select(bot, best);
        if (deploy(bot, entry) || build(bot, entry)) return true;
        var brain = CompanionActions.memory(bot);
        if (brain.hasUUID("Seller") && brain.getLong("SellerUntil") > bot.serverLevel().getGameTime()
                && shop(bot, entry, owner)) return true;
        return station(bot, entry)
                || CompanionWorkshop.maintain(bot, entry) || shop(bot, entry, owner) || collectIncome(bot, entry, owner);
    }

    static boolean collectIncome(CompanionPlayer bot, SiegeCompanions.Bot entry, net.minecraft.server.level.ServerPlayer owner) {
        var brain = CompanionActions.memory(bot);
        var level = bot.serverLevel();
        long now = level.getGameTime();
        if (!brain.contains("MyGenerator") || now < brain.getLong("CollectAt") || bot.getInventory().getFreeSlot() < 0) return false;
        var center = BlockPos.of(brain.getLong("MyGenerator"));
        brain.putLong("CollectAt", now + 120);
        if (!level.hasChunkAt(center) || bot.blocked(center) || !center.closerThan(bot.blockPosition(), entry.free ? 96 : 40)
                || !entry.free && owner != null && !center.closerThan(owner.blockPosition(), 30)) return false;
        var area = new net.minecraft.world.phys.AABB(center);
        if (level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, area.inflate(2),
                e -> e.isAlive() && e.getTags().contains("PVEEmeraldGenerator")).isEmpty()) {
            if (now > brain.getLong("ConstructionUntil")) brain.remove("MyGenerator");
            return false;
        }
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area.inflate(2, 4, 2),
                e -> e.isAlive() && e.getItem().is(Items.EMERALD) && !e.hasPickUpDelay() && e.getOwner() == null);
        if (drops.isEmpty() || !level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, area.inflate(12),
                e -> e.isAlive() && e.getTags().contains("PVEEnemy")).isEmpty()) return false;
        var drop = drops.get(0);
        if (bot.getBoundingBox().inflate(1, .5, 1).intersects(drop.getBoundingBox())) {
            int before = bot.getInventory().countItem(Items.EMERALD);
            drop.playerTouch(bot);
            int gained = bot.getInventory().countItem(Items.EMERALD) - before;
            if (gained <= 0) return false;
            SiegeCompanions.log(bot, entry, "Collected " + gained + " emeralds from generator");
            bot.stopWalking();
        } else {
            if (now >= brain.getLong("CollectUntil")) {
                brain.putLong("CollectUntil", now + 360);
                brain.putLong("CollectRest", now + 600);
            }
            walk(bot, drop.blockPosition());
            brain.putLong("CollectAt", now + 20);
            if (now + 20 >= brain.getLong("CollectUntil")) brain.putLong("CollectAt", brain.getLong("CollectRest"));
        }
        brain.putString("Task", "Collecting generator income");
        return true;
    }

    static boolean unpack(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var inv = bot.getInventory();
        var memory = CompanionActions.memory(bot);
        var level = bot.serverLevel();
        if (memory.contains("PlacedGearbox")) {
            var pos = BlockPos.of(memory.getLong("PlacedGearbox"));
            if (!level.hasChunkAt(pos)) return false;
            if (!(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity box)
                    || !box.getPersistentData().hasUUID("CompanionGearboxOwner")
                    || !box.getPersistentData().getUUID("CompanionGearboxOwner").equals(bot.getUUID())) {
                memory.remove("PlacedGearbox");
                return false;
            }
            if (bot.distanceToSqr(Vec3.atCenterOf(pos)) > 8) {
                if (bot.blocked(pos)) { bot.stopWalking(); return false; }
                walk(bot, pos);
                return true;
            }
            bot.stopWalking();
            if (!useBlock(bot, pos) || !(bot.containerMenu instanceof net.minecraft.world.inventory.ShulkerBoxMenu menu)) return false;
            int moved = 0;
            try {
                for (int slot = 0; slot < 27; slot++) {
                    int before = menu.getSlot(slot).getItem().getCount();
                    if (before == 0) continue;
                    menu.clicked(slot, 0, ClickType.QUICK_MOVE, bot);
                    moved += before - menu.getSlot(slot).getItem().getCount();
                }
            } finally {
                bot.closeContainer();
            }
            var name = box.getName().getString();
            if (moved > 0) SiegeCompanions.log(bot, entry, "Opened " + name + " / took " + moved + " items");
            if (box.isEmpty() && bot.gameMode.destroyBlock(pos)) {
                memory.remove("PlacedGearbox");
                return true;
            }
            return moved > 0;
        }
        int index = CompanionActions.find(inv, item -> Block.byItem(item.getItem()) instanceof ShulkerBoxBlock
                && item.hasCustomHoverName() && item.getTagElement("BlockEntityTag") != null
                && !item.getTagElement("BlockEntityTag").getList("Items", Tag.TAG_COMPOUND).isEmpty()
                && item.getHoverName().getString().toLowerCase(java.util.Locale.ROOT).matches(".*(gearbox|kit|refit|class).*"));
        if (index < 0) return false;
        for (var direction : Direction.Plane.HORIZONTAL) {
            var pos = bot.blockPosition().relative(direction);
            var floor = pos.below();
            if (!level.hasChunkAt(pos) || level.getBlockEntity(floor) != null || !level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()
                    || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
                    || !level.getEntities(bot, new net.minecraft.world.phys.AABB(pos), entity -> !entity.isSpectator()).isEmpty()) continue;
            String name = inv.getItem(index).getHoverName().getString();
            CompanionActions.select(bot, index);
            if (!useBlock(bot, floor)
                    || !(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity box)) continue;
            bot.stopWalking();
            box.getPersistentData().putUUID("CompanionGearboxOwner", bot.getUUID());
            box.setChanged();
            memory.putLong("PlacedGearbox", pos.asLong());
            SiegeCompanions.log(bot, entry, "Placed " + name);
            return true;
        }
        return false;
    }

    static boolean equip(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var inv = bot.getInventory();
        for (int i = 0; i < 36; i++) {
            var candidate = inv.getItem(i);
            if (!(candidate.getItem() instanceof ArmorItem armor)) continue;
            EquipmentSlot slot = armor.getEquipmentSlot();
            var old = bot.getItemBySlot(slot);
            if (armorValue(candidate) <= armorValue(old)) continue;
            bot.setItemSlot(slot, candidate);
            inv.setItem(i, old);
            SiegeCompanions.log(bot, entry, "Equipped " + candidate.getHoverName().getString());
            return true;
        }
        return false;
    }

    static double armorValue(ItemStack stack) {
        if (!(stack.getItem() instanceof ArmorItem armor)) return -1;
        return armor.getDefense() + armor.getToughness() * 1.5 + enchantmentValue(stack);
    }

    private static double enchantmentValue(ItemStack stack) {
        return EnchantmentHelper.getEnchantments(stack).values().stream().mapToInt(Integer::intValue).sum() * .5;
    }

    static int bestWeapon(Inventory inventory) {
        double best = -1;
        int index = -1;
        for (int i = 0; i < 36; i++) {
            var stack = inventory.getItem(i);
            double value = weaponValue(stack);
            if (value > best) { best = value; index = i; }
        }
        return index;
    }

    static double weaponValue(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof net.minecraft.world.item.DiggerItem
                && !(stack.getItem() instanceof net.minecraft.world.item.AxeItem)) return -1;
        var mods = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
        double damage = mods.get(Attributes.ATTACK_DAMAGE).stream().mapToDouble(m -> m.getAmount()).sum();
        double speed = 4 + mods.get(Attributes.ATTACK_SPEED).stream().mapToDouble(m -> m.getAmount()).sum();
        if (damage <= 0) return -1;
        return (damage + 1) * Math.sqrt(Math.max(.45, speed)) + enchantmentValue(stack) - wear(stack);
    }

    private static double wear(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() > stack.getMaxDamage() * .84 ? 2 : 0;
    }

    static int bestRanged(Inventory inv) {
        int slot = -1;
        double best = -1;
        for (int i = 0; i < 36; i++) {
            var item = inv.getItem(i);
            if (!(item.getItem() instanceof BowItem) && !(item.getItem() instanceof net.minecraft.world.item.CrossbowItem)) continue;
            double value = rangedValue(item);
            if (value > best) { best = value; slot = i; }
        }
        return slot;
    }

    private static double rangedValue(ItemStack item) {
        return 4 + (item.getItem() instanceof net.minecraft.world.item.CrossbowItem ? .15 : 0) + enchantmentValue(item) - wear(item);
    }

    static String structure(ItemStack item) {
        if (!item.is(Items.ARMOR_STAND) || item.getTagElement("EntityTag") == null) return "";
        var tags = item.getTagElement("EntityTag").getList("Tags", Tag.TAG_STRING);
        if (tags.size() != 1 || !tags.getString(0).endsWith("_Item")) return "";
        String name = tags.getString(0).replaceFirst("(?:Lv)?[123]?(?:_Item)$", "");
        return STRUCTURES.contains(name) ? name : "";
    }

    static String contract(ItemStack stack) {
        if (!stack.is(Items.ARMOR_STAND) || stack.getTagElement("EntityTag") == null) return "";
        var tags = stack.getTagElement("EntityTag").getList("Tags", Tag.TAG_STRING);
        if (tags.size() != 1) return "";
        String tag = tags.getString(0);
        if (tag.startsWith("PVEBuy") || tag.equals("PVEDefenderChampion_Item")) return "Recruit";
        if (tag.startsWith("PVEBackup")) return "Alliance";
        if (tag.startsWith("PVEBattleStandard")) return "Standard";
        if (tag.startsWith("PVE") && tag.endsWith("Trap_Item")) return "Trap";
        if (tag.equals("PVEReviveRandom")) return "Revive";
        if (tag.equals("PVERepairGate")) return "Repair";
        return "";
    }

    static boolean deploy(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var inv = bot.getInventory();
        var brain = CompanionActions.memory(bot);
        long now = bot.serverLevel().getGameTime();
        if (now < brain.getLong("DeployAt")) return false;
        int index = CompanionActions.find(inv, item -> !contract(item).isEmpty());
        if (index < 0) return false;
        String kind = contract(inv.getItem(index));
        var level = bot.serverLevel();
        var gate = CompanionObjectives.sites(level).gate();
        if (kind.equals("Revive") && level.players().stream().noneMatch(player -> player.getTags().contains("PVEDead"))) return false;
        if (kind.equals("Repair") && gate == null) return false;
        if (gate != null && !kind.equals("Revive") && !bot.blockPosition().closerThan(gate, kind.equals("Repair") ? 4 : 9)) {
            if (bot.blocked(gate)) return false;
            walk(bot, gate);
            brain.putString("Task", "Moving to deploy " + kind);
            return true;
        }
        for (var pos : BlockPos.withinManhattan(bot.blockPosition(), 3, 1, 3)) {
            var floor = pos.below();
            if (bot.blockPosition().closerThan(pos, 1.5) || !bot.blockPosition().closerThan(pos, 3.1)
                    || !level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()
                    || level.getBlockEntity(floor) != null || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
                    || !level.getEntities(bot, new net.minecraft.world.phys.AABB(pos).expandTowards(0, 1, 0)).isEmpty()) continue;
            if (kind.equals("Repair") && !pos.closerThan(gate, 6)) continue;
            bot.stopWalking();
            CompanionActions.select(bot, index);
            String title = bot.getMainHandItem().getHoverName().getString();
            int before = bot.getMainHandItem().getCount();
            if (!useBlock(bot, floor) || bot.getMainHandItem().getCount() >= before) continue;
            bot.swing(InteractionHand.MAIN_HAND, true);
            brain.putLong("DeployAt", now + 70);
            brain.putLong(kind + "At", now + (kind.equals("Alliance") ? 1200 : 300));
            SiegeCompanions.log(bot, entry, "Placed " + title + " at " + pos.toShortString());
            return true;
        }
        brain.putLong("DeployAt", now + 60);
        return false;
    }

    private static boolean build(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        int index = CompanionActions.find(bot.getInventory(), item -> !structure(item).isEmpty());
        var brain = CompanionActions.memory(bot);
        long now = bot.serverLevel().getGameTime();
        if (index < 0 || now < brain.getLong("BuildAt")) return false;
        var level = bot.serverLevel();
        String type = structure(bot.getInventory().getItem(index));
        var map = CompanionObjectives.sites(level);
        BlockPos anchor = map.gate() == null ? map.alliance() : map.gate();
        if (anchor == null) anchor = bot.blockPosition();
        BlockPos chosen = planSite(bot, type, map, anchor, bot.getInventory().getItem(index));
        if (chosen == null) {
            if (brain.getBoolean("Surveying")) return true;
            brain.putLong("BuildAt", now + 180);
            return false;
        }
        if (!trimGrass(bot, chosen, brain.getInt("SiteRadius"))) return true;
        var occupied = level.getEntities(bot, new net.minecraft.world.phys.AABB(chosen).expandTowards(0, 1, 0),
                entity -> entity.isAlive() && !entity.isSpectator());
        if (!occupied.isEmpty()) {
            for (var entity : occupied) if (entity instanceof net.minecraft.world.entity.item.ItemEntity drop
                    && bot.getBoundingBox().inflate(1, .5, 1).intersects(drop.getBoundingBox())) drop.playerTouch(bot);
            if (occupied.stream().anyMatch(e -> !e.isRemoved())) {
                int tries = brain.getInt("SiteWait") + 1;
                brain.putInt("SiteWait", tries);
                if (tries >= 5) {
                    brain.remove("BuildSite");
                    brain.remove("SiteWait");
                    brain.putLong("BuildAt", now + 40);
                    SiegeCompanions.log(bot, entry, "Building center obstructed / seeking another site");
                } else if (occupied.stream().anyMatch(e -> e instanceof net.minecraft.world.entity.item.ItemEntity)) walk(bot, chosen);
                else bot.stopWalking();
                return true;
            }
        }
        brain.remove("SiteWait");
        if (bot.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(chosen))) { walk(bot, chosen.offset(2,0,0)); return true; }
        if (bot.distanceToSqr(Vec3.atBottomCenterOf(chosen)) > 10) { walk(bot, chosen); return true; }
        bot.stopWalking();
        index = CompanionActions.find(bot.getInventory(), stack -> structure(stack).equals(type));
        if (index < 0) return false;
        CompanionActions.select(bot, index);
        String name = bot.getMainHandItem().getHoverName().getString();
        int before = bot.getMainHandItem().getCount();
        if (!useBlock(bot, chosen.below()) || bot.getMainHandItem().getCount() >= before) {
            int attempts = brain.getInt("PlaceAttempts") + 1;
            brain.putInt("PlaceAttempts", attempts);
            if (attempts >= 3) {
                brain.remove("BuildSite");
                brain.remove("PlaceAttempts");
                brain.putLong("BuildAt", now + 60);
                SiegeCompanions.log(bot, entry, "Placement blocked / keeping " + name);
            } else walk(bot, chosen.offset(attempts == 1 ? -2 : 2,0,0));
            return true;
        }
        brain.remove("PlaceAttempts");
        brain.remove("BuildSite");
        brain.putLong("BuildAt", now + 220);
        if (type.equals("PVEEmeraldGenerator")) brain.putLong("MyGenerator", chosen.asLong());
        brain.putString("Constructing", type);
        brain.putLong("ConstructionUntil", now + 140);
        brain.putString("Task", "Building " + name);
        brain.putInt("Built", brain.getInt("Built") + 1);
        SiegeCompanions.log(bot, entry, "Placed " + name + " at " + chosen.toShortString());
        CompanionActions.talk(bot, "build", name);
        return true;
    }

    private static BlockPos planSite(CompanionPlayer bot, String type, CompanionObjectives.Sites map, BlockPos anchor, ItemStack contract) {
        var brain = CompanionActions.memory(bot);
        var level = bot.serverLevel();
        String tag = contract.getTagElement("EntityTag").getList("Tags", Tag.TAG_STRING).getString(0);
        int footprint = switch (type) {
            case "PVEDefenderBastion" -> 12;
            case "PVEMageChapel", "PVECavalryStable", "PVEShieldBarracks" -> 8;
            case "PVERecruitCamp", "PVEGrandMusterBell" -> 7;
            case "PVEAirRepeller", "PVEEmeraldGenerator", "PVEItemCollector" -> 3;
            case "PVEArcherTower", "PVEWizardTower", "PVEHymnSpire", "PVEMortar", "PVEInfernoTower" ->
                    tag.endsWith("3_Item") ? 5 : tag.endsWith("2_Item") ? 4 : 3;
            case "PVEGiantXbow", "PVEFireXbow", "PVEIceXbow", "PVESiegeObservatory", "PVEGatewrightWorkshop", "PVEArcaneBattery", "PVESoulAnchorMonolith" -> 4;
            default -> 5;
        };
        BlockPos chosen = brain.contains("BuildSite") && type.equals(brain.getString("BuildType")) ? BlockPos.of(brain.getLong("BuildSite")) : null;
        if (chosen == null || bot.blocked(chosen) || !clearSite(bot, chosen, footprint, map)) {
            chosen = null;
            var alliance = map.alliance();
            Vec3 heading = alliance == null ? new Vec3(1, 0, 0) : Vec3.atBottomCenterOf(alliance).subtract(Vec3.atBottomCenterOf(anchor)).multiply(1, 0, 1).normalize();
            if (heading.lengthSqr() < .01) heading = new Vec3(1, 0, 0);
            boolean rear = type.equals("PVEEmeraldGenerator") || type.equals("PVERecruitCamp") || type.equals("PVEFieldHospital");
            int shift = bot.getRandom().nextInt(31);
            // Sample both sides of the lane, then the courtyard near Alliance Spot.
            for (int i = 0; i < 32 && !brain.getBoolean("Surveying"); i++) {
                int n = (i * 37 + shift) % 128;
                int back = 9 + (n / 16) * 6 + (rear ? 8 : 0);
                int lateral = (n % 2 == 0 ? -1 : 1) * (footprint + 1 + n % 16 / 2 * 4);
                if (type.equals("PVEGatewrightWorkshop") && back * back + lateral * lateral > 19 * 19) continue;
                var trial = BlockPos.containing(Vec3.atBottomCenterOf(anchor).add(heading.scale(back)).add(-heading.z * lateral, 0, heading.x * lateral));
                trial = CompanionObjectives.safeFeet(level, trial, 1);
                if (trial != null && trial.getX() - bot.getBlockX() >= -50 + footprint && trial.getX() - bot.getBlockX() < 50 - footprint
                        && trial.getZ() - bot.getBlockZ() >= -50 + footprint && trial.getZ() - bot.getBlockZ() < 50 - footprint && !bot.blocked(trial) && clearSite(bot, trial, footprint, map)) { chosen = trial; break; }
            }
            if (chosen == null) chosen = survey(bot, type, footprint, map, anchor, rear);
            if (chosen == null) {
                brain.remove("BuildSite");
                return null;
            }
            brain.putLong("BuildSite", chosen.asLong());
            brain.putString("BuildType", type);
        }
        brain.remove("Surveying");
        SURVEYS.remove(bot);
        brain.putInt("SiteRadius", footprint);
        brain.putLong("SiteUntil", level.getGameTime() + 240);
        return chosen;
    }

    private static boolean grass(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS);
    }

    private static boolean trimGrass(CompanionPlayer bot, BlockPos center, int radius) {
        var level = bot.serverLevel();
        var brain = CompanionActions.memory(bot);
        BlockPos next = null;
        double distance = Double.MAX_VALUE;
        int cut = 0;
        for (var pos : BlockPos.betweenClosed(center.offset(-radius,0,-radius), center.offset(radius,0,radius))) {
            if (!grass(level.getBlockState(pos))) continue;
            double d = bot.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos));
            if (d <= 16 && cut < 8) {
                if (cut++ == 0) {
                    bot.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(pos));
                    bot.swing(InteractionHand.MAIN_HAND, true);
                }
                if (bot.gameMode.destroyBlock(pos.immutable())) continue;
                brain.remove("BuildSite");
                brain.putLong("BuildAt", level.getGameTime() + 100);
                return false;
            }
            if (d < distance) { next = pos.immutable(); distance = d; }
        }
        if (next == null) return true;
        if (bot.blocked(next)) {
            brain.remove("BuildSite");
            brain.putLong("BuildAt", level.getGameTime() + 25);
            return false;
        }
        brain.putString("Task", "Clearing grass for " + brain.getString("BuildType"));
        walk(bot, next);
        return false;
    }

    private static final java.util.WeakHashMap<CompanionPlayer, Survey> SURVEYS = new java.util.WeakHashMap<>();
    private static final class Survey {
        final BlockPos origin;
        final String type;
        final int[] heights = new int[101], squares = new int[101];
        int row;
        BlockPos best;
        double score = Double.MAX_VALUE;
        Survey(BlockPos origin, String type) { this.origin = origin; this.type = type; }
    }

    // Largest flat square ending at each column. Scan each column once, in bounded slices.
    private static BlockPos survey(CompanionPlayer bot, String type, int r, CompanionObjectives.Sites map, BlockPos anchor, boolean rear) {
        var level = bot.serverLevel();
        var brain = CompanionActions.memory(bot);
        Survey scan = SURVEYS.get(bot);
        if (scan == null || !type.equals(scan.type) || !scan.origin.closerThan(bot.blockPosition(), 12)) {
            scan = new Survey(bot.blockPosition(), type);
            SURVEYS.put(bot, scan);
        }
        var cursor = new BlockPos.MutableBlockPos();
        int end = Math.min(100, scan.row + 10);
        for (; scan.row < end; scan.row++) {
            int diagonal = 0, diagonalY = 0;
            for (int col = 1; col <= 100; col++) {
                int x = scan.origin.getX() + col - 51, z = scan.origin.getZ() + scan.row - 50;
                int y = Integer.MIN_VALUE;
                cursor.set(x, scan.origin.getY(), z);
                if (level.hasChunkAt(cursor)) {
                    for (int h = 3; h >= -5; h--) {
                        cursor.setY(scan.origin.getY() + h);
                        var ground = level.getBlockState(cursor);
                        if (ground.isAir() || grass(ground)) continue;
                        if ((ground.isCollisionShapeFullBlock(level, cursor) || ground.is(Blocks.DIRT_PATH))
                                && ground.getFluidState().isEmpty() && !ground.hasBlockEntity()) {
                            y = cursor.getY() + 1;
                            for (int j = 0; j < 5; j++) {
                                var state = level.getBlockState(cursor.move(Direction.UP));
                                if (!state.isAir() && !(j < 2 && grass(state))) { y = Integer.MIN_VALUE; break; }
                            }
                        }
                        break;
                    }
                }
                int top = scan.squares[col], topY = scan.heights[col];
                int size = y == Integer.MIN_VALUE ? 0 : y == topY && y == diagonalY && y == scan.heights[col-1]
                        ? 1 + Math.min(diagonal, Math.min(top, scan.squares[col-1])) : 1;
                scan.heights[col] = y;
                scan.squares[col] = size;
                diagonal = top;
                diagonalY = topY;
                if (size < 2*r + 1) continue;
                var center = new BlockPos(x-r,y,z-r);
                if (type.equals("PVEGatewrightWorkshop") && !center.closerThan(anchor, 19)) continue;
                double score = center.distSqr(rear && map.alliance() != null ? map.alliance() : anchor) + center.distSqr(scan.origin) * .35;
                if (score < scan.score && !bot.blocked(center) && clearSite(bot, center, r, map)) {
                    scan.best = center;
                    scan.score = score;
                }
            }
        }
        if (scan.row < 100) {
            brain.putBoolean("Surveying", true);
            brain.putString("Task", "Scouting building sites / " + scan.row + "%");
            brain.putLong("MaintenanceAt", level.getGameTime() + 5);
            brain.putLong("SupplyWalkUntil", level.getGameTime() + 12);
            bot.stopWalking();
            return null;
        }
        SURVEYS.remove(bot);
        brain.remove("Surveying");
        return scan.best != null && clearSite(bot, scan.best, r, map) ? scan.best : null;
    }

    private static boolean clearSite(CompanionPlayer bot, BlockPos pos, int radius, CompanionObjectives.Sites sites) {
        var level = bot.serverLevel();
        if (!level.hasChunkAt(pos) || sites.alliance() != null && pos.closerThan(sites.alliance(), radius + 4)
                || sites.gate() != null && pos.closerThan(sites.gate(), radius + 4)) return false;
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return false;
        if (!level.hasChunkAt(pos.offset(-radius,0,-radius)) || !level.hasChunkAt(pos.offset(radius,0,radius))) return false;
        var box = new net.minecraft.world.phys.AABB(pos).inflate(radius, 4, radius);
        if (!level.getEntities(bot, box, entity -> entity instanceof AbstractVillager
                || entity.getTags().contains("PVEBuilding") || entity.getTags().contains("PVEKing")
                || entity.getTags().contains("PVEGate")).isEmpty()) return false;
        for (var other : level.players()) {
            if (!(other instanceof CompanionPlayer buddy) || other == bot) continue;
            var state = CompanionActions.memory(buddy);
            if (state.contains("BuildSite") && state.getLong("SiteUntil") > level.getGameTime()
                    && pos.closerThan(BlockPos.of(state.getLong("BuildSite")), radius + state.getInt("SiteRadius") + 1)) return false;
        }
        var cursor = new BlockPos.MutableBlockPos();
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            cursor.setWithOffset(pos, x, -1, z);
            var ground = level.getBlockState(cursor);
            if ((!ground.isCollisionShapeFullBlock(level, cursor) && !ground.is(Blocks.DIRT_PATH))
                    || !ground.getFluidState().isEmpty() || ground.hasBlockEntity()) return false;
            for (int h = 0; h < 5; h++) {
                cursor.move(Direction.UP);
                var cell = level.getBlockState(cursor);
                if (!cell.isAir() && !(h < 2 && grass(cell))) return false;
            }
        }
        return true;
    }

    private record Purchase(AbstractVillager seller, MerchantOffer offer, double score) {}

    static boolean shop(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        return shop(bot, entry, null);
    }

    private static boolean shop(CompanionPlayer bot, SiegeCompanions.Bot entry, net.minecraft.server.level.ServerPlayer owner) {
        var inventory = bot.getInventory();
        int purse = inventory.countItem(Items.EMERALD) + 9 * inventory.countItem(Items.EMERALD_BLOCK);
        var brain = CompanionActions.memory(bot);
        long now = bot.serverLevel().getGameTime();
        if (inventory.getFreeSlot() < 0 || now < brain.getLong("ShopAt")) return false;
        var budget = new CompanionBudget(bot, purse);
        Purchase best = null, emergency = null;
        var merchants = CompanionObjectives.sites(bot.serverLevel()).merchants();
        double maximum = entry.free ? 192 * 192 : 64 * 64;
        boolean saving = brain.getInt("RankCost") > 0 && (brain.getBoolean("ProjectBought") || brain.getInt("BudgetTier") <= 1);
        for (var id : merchants) {
            if (!(bot.serverLevel().getEntity(id) instanceof AbstractVillager merchant) || !merchant.isAlive() || merchant.isTrading()) continue;
            double distance = bot.distanceToSqr(merchant);
            if (distance > maximum || owner != null && !entry.free && merchant.distanceToSqr(owner) > 56 * 56 || bot.blocked(merchant.blockPosition())) continue;
            for (var offer : merchant.getOffers()) {
                if (offer.isOutOfStock()) continue;
                var result = offer.getResult();
                if (saving && !result.isEdible() && !result.is(ItemTags.ARROWS)
                        && !(result.is(Items.ARMOR_STAND) && structure(result).equals("PVEAirRepeller"))) continue;
                if (currency(offer.getCostA()) == 0 || !offer.getCostB().isEmpty() && currency(offer.getCostB()) == 0) continue;
                int priority = budget.score(offer, wanted(bot, entry, result, purse));
                if (priority <= 0) continue;
                double score = priority - Math.sqrt(distance) * .003;
                if (brain.hasUUID("Seller") && id.equals(brain.getUUID("Seller"))) score += .8;
                if (priority >= 4000) {
                    if (emergency == null || score > emergency.score()) emergency = new Purchase(merchant, offer, score);
                } else if (best == null || score > best.score()) best = new Purchase(merchant, offer, score);
            }
        }
        budget.plan(best == null ? null : best.offer(), entry);
        if (emergency != null) best = emergency;
        if (best == null || !canPay(inventory, best.offer())) {
            brain.remove("Seller");
            brain.putLong("ShopAt", now + 50 + bot.getRandom().nextInt(16));
            return false;
        }
        String building = structure(best.offer().getResult());
        if (!building.isEmpty()) {
            var map = CompanionObjectives.sites(bot.serverLevel());
            var anchor = map.gate() == null ? map.alliance() : map.gate();
            if (planSite(bot, building, map, anchor == null ? bot.blockPosition() : anchor, best.offer().getResult()) == null) {
                if (brain.getBoolean("Surveying")) return true;
                brain.putLong("NoRoom" + building, now + 600);
                brain.putLong("ShopAt", now + 40);
                SiegeCompanions.log(bot, entry, "No safe site for " + best.offer().getResult().getHoverName().getString() + " / keeping funds");
                brain.putLong("BuildingRetry", now + 600);
                budget.plan(null, entry);
                return false;
            }
        }
        boolean going = brain.hasUUID("Seller") && brain.getUUID("Seller").equals(best.seller().getUUID());
        var seller = best.seller();
        if (bot.distanceToSqr(seller) > 16 || !bot.hasLineOfSight(seller)) {
            if (!going) {
                brain.putUUID("Seller", seller.getUUID());
                brain.putLong("SellerUntil", now + 600);
            }
            brain.putString("Task", "Walking to " + seller.getName().getString());
            BlockPos approach = seller.blockPosition();
            double closest = Double.MAX_VALUE;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                var point = CompanionObjectives.safeFeet(bot.serverLevel(), seller.blockPosition().relative(side, 2), 1);
                double dist = bot.blockPosition().distSqr(point);
                if (dist < closest && !bot.blocked(point) && bot.serverLevel().noCollision(bot, bot.getBoundingBox().move(
                        Vec3.atBottomCenterOf(point).subtract(bot.position()))) && bot.serverLevel().clip(new net.minecraft.world.level.ClipContext(
                        Vec3.atBottomCenterOf(point).add(0, bot.getEyeHeight(), 0), seller.getEyePosition(),
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, bot))
                        .getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                    closest = dist;
                    approach = point;
                }
            }
            walk(bot, approach);
            return true;
        }
        brain.remove("Seller");
        bot.stopWalking();
        bot.lookAt(EntityAnchorArgument.Anchor.EYES, seller.getEyePosition());
        var offer = best.offer();
        var a = offer.getCostA().copy();
        var b = offer.getCostB().copy();
        if (!canPay(inventory, offer) || !offer.take(a.copy(), b.copy())) return false;
        int emeraldCost = currency(a) + currency(b);
        if (emeraldCost > 0) {
            int loose = Math.min(available(inventory, new ItemStack(Items.EMERALD)), emeraldCost);
            int blocks = (emeraldCost - loose + 8) / 9;
            int change = loose + blocks * 9 - emeraldCost;
            if (change > 0 && inventory.items.stream().filter(ItemStack::isEmpty).count() < 2
                    && inventory.items.stream().noneMatch(stack -> stack.is(Items.EMERALD_BLOCK) && stack.getCount() <= blocks
                            || stack.is(Items.EMERALD) && stack.getCount() <= loose)) return false;
            spend(inventory, new ItemStack(Items.EMERALD, loose));
            spend(inventory, new ItemStack(Items.EMERALD_BLOCK, blocks));
            if (change > 0) SiegeCompanions.give(bot, new ItemStack(Items.EMERALD, change));
        }
        if (currency(a) == 0) spend(inventory, a);
        if (currency(b) == 0) spend(inventory, b);
        offer.increaseUses();
        var item = offer.assemble();
        String title = item.getHoverName().getString();
        int count = item.getCount();
        budget.paid(item, emergency != null);
        SiegeCompanions.give(bot, item);
        inventory.setChanged();
        brain.putString("Task", "Shopping with " + seller.getName().getString());
        bot.swing(InteractionHand.MAIN_HAND, true);
        brain.putLong("ShopAt", now + 30);
        brain.putInt("Orders", brain.getInt("Orders") + 1);

        SiegeCompanions.log(bot, entry, "Bought " + count + "x " + title + " from " + seller.getName().getString()
                + " / " + a.getCount() + " " + a.getHoverName().getString() + (b.isEmpty() ? "" : " + " + b.getCount() + " " + b.getHoverName().getString()));
        CompanionActions.talk(bot, "trade", title);
        return true;
    }

    private static int wanted(CompanionPlayer bot, SiegeCompanions.Bot entry, ItemStack item, int purse) {
        var inv = bot.getInventory();
        if (item.is(Items.MILK_BUCKET)) return inv.countItem(Items.MILK_BUCKET) == 0 && needsMilk(bot) ? 54 : 0;
        if (item.is(Items.POTION)) return inv.countItem(Items.POTION) < 2 && helpfulPotion(bot, item, true)
                && CompanionActions.find(inv, own -> ItemStack.isSameItemSameTags(item, own)) < 0 ? 26 : 0;
        if (item.is(Items.TOTEM_OF_UNDYING)) return inv.countItem(Items.TOTEM_OF_UNDYING) < 2 ? 52 : 0;
        if (item.is(ItemTags.ARROWS)) return entry.path.equals("archer") && inv.countItem(Items.ARROW) < 24 ? 47 : 0;
        if (item.isEdible()) return CompanionActions.find(inv, ItemStack::isEdible) < 0 || bot.getFoodData().getFoodLevel() < 16 && inv.countItem(item.getItem()) < 8 ? 55 : 0;
        if (item.getItem() instanceof ArmorItem armor) return armorValue(item) > armorValue(bot.getItemBySlot(armor.getEquipmentSlot())) + .5
                && CompanionActions.find(inv, own -> ItemStack.isSameItemSameTags(own, item)) < 0 ? 28 : 0;
        if (weaponValue(item) > 0) {
            int best = bestWeapon(inv);
            return best < 0 || weaponValue(item) > weaponValue(inv.getItem(best)) + .5 ? 31 : 0;
        }
        if (entry.path.equals("archer") && (item.getItem() instanceof BowItem || item.getItem() instanceof net.minecraft.world.item.CrossbowItem)) {
            int best = bestRanged(inv);
            return best < 0 ? 48 : rangedValue(item) > rangedValue(inv.getItem(best)) + .4 ? 30 : 0;
        }
        if (item.is(Items.LAPIS_LAZULI)) return bot.experienceLevel >= 3 && inv.countItem(Items.LAPIS_LAZULI) < 4 ? 20 : 0;
        int magic = CompanionWorkshop.wantsMagic(bot, entry, item);
        if (magic > 0) return magic;
        String kind = contract(item);
        if (!kind.isEmpty()) {
            var brain = CompanionActions.memory(bot);
            long now = bot.serverLevel().getGameTime();
            if (now < brain.getLong(kind + "At") || CompanionActions.find(inv, held -> !contract(held).isEmpty()) >= 0) return 0;
            return switch (kind) {
                case "Revive" -> bot.serverLevel().players().stream().anyMatch(player -> player.getTags().contains("PVEDead")) ? 80 : 0;
                case "Repair" -> CompanionObjectives.sites(bot.serverLevel()).gate() != null
                        && !bot.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                        new net.minecraft.world.phys.AABB(CompanionObjectives.sites(bot.serverLevel()).gate()).inflate(3),
                        mob -> mob.getTags().contains("PVEGate") && mob.getHealth() < mob.getMaxHealth() * .65F).isEmpty() ? 50 : 0;
                case "Alliance" -> 37;
                case "Recruit" -> 34;
                default -> 24;
            };
        }
        String structure = structure(item);
        if (structure.isEmpty() || bot.serverLevel().getGameTime() < CompanionActions.memory(bot).getLong("NoRoom" + structure) || bot.serverLevel().getGameTime() < CompanionActions.memory(bot).getLong("BuildAt")
                || CompanionActions.find(inv, existing -> !structure(existing).isEmpty()) >= 0) return 0;
        if (structure.equals("PVEGatewrightWorkshop") && CompanionObjectives.sites(bot.serverLevel()).gate() == null) return 0;
        return 29 + Math.floorMod(structure.hashCode() ^ bot.getUUID().hashCode()
                ^ CompanionActions.memory(bot).getInt("Built") * 31, 10);
    }

    static boolean needsMilk(CompanionPlayer bot) {
        return bot.getActiveEffects().stream().anyMatch(e -> e.getDuration() > 100 &&
                (e.getEffect() == net.minecraft.world.effect.MobEffects.POISON || e.getEffect() == net.minecraft.world.effect.MobEffects.WITHER));
    }

    static boolean helpfulPotion(CompanionPlayer bot, ItemStack stack, boolean combat) {
        if (!stack.is(Items.POTION)) return false;
        var effects = net.minecraft.world.item.alchemy.PotionUtils.getMobEffects(stack);
        if (effects.stream().anyMatch(e -> !e.getEffect().isBeneficial())) return false;
        for (var effect : effects) {
            var type = effect.getEffect();
            if (bot.hasEffect(type)) continue;
            if (type == net.minecraft.world.effect.MobEffects.HEAL || type == net.minecraft.world.effect.MobEffects.REGENERATION) {
                if (bot.getHealth() < bot.getMaxHealth() * .65F) return true;
            } else if (combat && (type == net.minecraft.world.effect.MobEffects.DAMAGE_BOOST
                    || type == net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED
                    || type == net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) return true;
        }
        return false;
    }

    private static int price(ItemStack cost) { return cost.getCount() * (cost.is(Items.EMERALD_BLOCK) ? 9 : 1); }

    static int currency(ItemStack stack) {
        return (stack.is(Items.EMERALD) || stack.is(Items.EMERALD_BLOCK)) && !stack.hasTag() ? price(stack) : 0;
    }

    private static boolean canPay(Inventory inv, MerchantOffer offer) {
        var a = offer.getCostA();
        var b = offer.getCostB();
        int cost = currency(a) + currency(b);
        if (cost > 0) {
            return available(inv, new ItemStack(Items.EMERALD)) + 9 * available(inv, new ItemStack(Items.EMERALD_BLOCK)) >= cost
                    && (currency(a) > 0 || available(inv, a) >= a.getCount())
                    && (b.isEmpty() || currency(b) > 0 || available(inv, b) >= b.getCount());
        }
        boolean same = !b.isEmpty() && ItemStack.isSameItemSameTags(a, b);
        return available(inv, a) >= a.getCount() + (same ? b.getCount() : 0)
                && (b.isEmpty() || same || available(inv, b) >= b.getCount());
    }

    private static int available(Inventory inv, ItemStack cost) {
        int result = 0;
        for (int i = 0; i < 36; i++) if (ItemStack.isSameItemSameTags(inv.getItem(i), cost)) result += inv.getItem(i).getCount();
        return result;
    }

    private static void spend(Inventory inv, ItemStack cost) {
        int remaining = cost.getCount();
        for (int i = 0; i < 36 && remaining > 0; i++) {
            var stack = inv.getItem(i);
            if (!ItemStack.isSameItemSameTags(stack, cost)) continue;
            int count = Math.min(remaining, stack.getCount());
            inv.removeItem(i, count);
            remaining -= count;
        }
    }

    private static boolean station(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var inv = bot.getInventory();
        if (entry.path.equals("archer") && inv.countItem(Items.ARROW) < 10
                && inv.countItem(Items.STICK) > 0 && inv.countItem(Items.FLINT) > 0 && inv.countItem(Items.FEATHER) > 0) {
            var table = nearby(bot, Blocks.CRAFTING_TABLE);
            if (table != null) return craft(bot, entry, table);
        }
        int gear = entry.path.equals("archer") ? bestRanged(inv) : -1;
        if (gear < 0 || inv.getItem(gear).isEnchanted()) gear = bestWeapon(inv);
        if (gear < 0 || inv.getItem(gear).isEnchanted() || !inv.getItem(gear).isEnchantable()) {
            for (int i = 36; i < 40; i++) {
                if (inv.getItem(i).isEnchantable() && !inv.getItem(i).isEnchanted()) { gear = i; break; }
            }
        }
        if (gear < 0 || inv.getFreeSlot() < 0 || !inv.getItem(gear).isEnchantable() || inv.getItem(gear).isEnchanted()
                || bot.experienceLevel < 3 || inv.countItem(Items.LAPIS_LAZULI) == 0) return false;
        var table = nearby(bot, Blocks.ENCHANTING_TABLE);
        return table != null && enchant(bot, entry, table, gear);
    }

    static BlockPos nearby(CompanionPlayer bot, Block type) {
        var level = bot.serverLevel();
        if (type == Blocks.CRAFTING_TABLE || !(type instanceof net.minecraft.world.level.block.EntityBlock)) {
            for (var pos : BlockPos.withinManhattan(bot.blockPosition(), 8, 2, 8))
                if (level.hasChunkAt(pos) && level.getBlockState(pos).is(type) && !bot.blocked(pos)) return pos.immutable();
            return null;
        }
        var origin = bot.chunkPosition();
        double nearest = 48 * 48;
        BlockPos best = null;
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            var chunk = level.getChunkSource().getChunkNow(origin.x + dx, origin.z + dz);
            if (chunk == null) continue;
            for (var pos : chunk.getBlockEntities().keySet()) {
                double distance = bot.blockPosition().distSqr(pos);
                if (distance >= nearest || !level.getBlockState(pos).is(type) || bot.blocked(pos)) continue;
                if (type == Blocks.CHEST || type == Blocks.BARREL) {
                    if (!(chunk.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity box)
                            || box.saveWithoutMetadata().contains("LootTable") || type == Blocks.CHEST && net.minecraft.world.level.block.ChestBlock.isChestBlockedAt(level, pos)) continue;
                    boolean vacant = false;
                    for (int i = 0; i < box.getContainerSize(); i++) {
                        if (box.getItem(i).isEmpty()) { vacant = true; break; }
                    }
                    if (!vacant) continue;
                }
                best = pos;
                nearest = distance;
            }
        }
        return best;
    }

    static void walk(CompanionPlayer bot, BlockPos goal) {
        bot.walkTo(goal);
        CompanionActions.memory(bot).putLong("SupplyWalkUntil", bot.serverLevel().getGameTime() + 41);
    }

    static boolean useBlock(CompanionPlayer bot, BlockPos block) {
        Vec3 top = Vec3.atCenterOf(block).add(0, .5, 0);
        bot.lookAt(EntityAnchorArgument.Anchor.EYES, top);
        var hit = new BlockHitResult(top, Direction.UP, block, false);
        return bot.gameMode.useItemOn(bot, bot.level(), bot.getMainHandItem(), InteractionHand.MAIN_HAND, hit).consumesAction();
    }

    static boolean craft(CompanionPlayer bot, SiegeCompanions.Bot entry, BlockPos table) {
        if (bot.distanceToSqr(Vec3.atCenterOf(table)) > 9) { walk(bot, table.above()); return true; }
        bot.stopWalking();
        if (!useBlock(bot, table) || !(bot.containerMenu instanceof CraftingMenu menu)) return false;
        try {
            var inv = bot.getInventory();
            var ingredients = List.of(Items.FLINT, Items.STICK, Items.FEATHER);
            for (int i = 0; i < ingredients.size(); i++) {
                Item ingredient = ingredients.get(i);
                int slot = CompanionActions.find(inv, item -> item.is(ingredient));
                if (slot < 0) return false;
                menu.setCarried(inv.removeItem(slot, 1));
                menu.clicked(1 + i * 3, 0, ClickType.PICKUP, bot);
                SiegeCompanions.give(bot, menu.getCarried());
                menu.setCarried(ItemStack.EMPTY);
            }
            if (!menu.getSlot(0).getItem().is(Items.ARROW)) return false;
            int before = inv.countItem(Items.ARROW);
            menu.clicked(0, 0, ClickType.QUICK_MOVE, bot);
            if (inv.countItem(Items.ARROW) <= before) return false;
            SiegeCompanions.log(bot, entry, "Crafted arrows at a crafting table");
            return true;
        } finally {
            bot.closeContainer();
        }
    }

    static boolean enchant(CompanionPlayer bot, SiegeCompanions.Bot entry, BlockPos table, int gear) {
        if (bot.distanceToSqr(Vec3.atCenterOf(table)) > 9) { walk(bot, table.above()); return true; }
        bot.stopWalking();
        if (!useBlock(bot, table) || !(bot.containerMenu instanceof EnchantmentMenu menu)) return false;
        try {
            var inv = bot.getInventory();
            int lapis = CompanionActions.find(inv, stack -> stack.is(Items.LAPIS_LAZULI));
            if (lapis < 0) return false;
            var item = inv.removeItem(gear, 1);
            String name = item.getHoverName().getString();
            menu.setCarried(item);
            menu.clicked(0, 0, ClickType.PICKUP, bot);
            SiegeCompanions.give(bot, menu.getCarried());
            menu.setCarried(inv.removeItem(lapis, 3));
            menu.clicked(1, 0, ClickType.PICKUP, bot);
            SiegeCompanions.give(bot, menu.getCarried());
            menu.setCarried(ItemStack.EMPTY);
            for (int option = 2; option >= 0; option--) {
                if (menu.costs[option] <= 0 || menu.costs[option] > bot.experienceLevel || !menu.clickMenuButton(bot, option)) continue;
                SiegeCompanions.log(bot, entry, "Enchanted " + name + " at an enchanting table");
                return true;
            }
            return false;
        } finally {
            bot.closeContainer();
        }
    }
}
