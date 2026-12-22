package com.rabpitz.siegeeventcard;

import com.rabpitz.classprogression.data.ClassDataLoader;
import com.rabpitz.classprogression.data.SubclassCatalog;
import com.rabpitz.classprogression.data.SkillUpgrades;
import com.rabpitz.classprogression.server.ClassProgressionServer;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.server.CombatAbilities;
import com.rabpitz.classskilltree.server.SkillTreeServer;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

final class CompanionActions {
    private static final boolean BETTER_COMBAT = ModList.get().isLoaded("bettercombat");
    private static final boolean REVIVAL = ModList.get().isLoaded("hardcorerevival");

    private static final List<String> STANDING_CRIT = List.of("warrior_kingdom_emperor_passive", "warrior_castle_rook_passive",
            "warrior_banner_of_last_war_passive", "rogue_ninjutsu_passive", "mage_phoenix_master_passive");
    private static final List<String> SNEAK_CRIT = List.of("warrior_ice_field_passive", "warrior_hell_passive",
            "rogue_time_freeze_passive", "rogue_pirates_graveyard_passive");
    private static final List<String> SNEAK_HIT = List.of("rogue_dazzling_cut_passive", "rogue_mirror_self_passive",
            "rogue_executor_passive");

    private CompanionActions() {}

    static CompoundTag memory(CompanionPlayer bot) {
        var root = bot.getPersistentData();
        if (!root.contains("SEC_PlayerCompanionBrain")) root.put("SEC_PlayerCompanionBrain", new CompoundTag());
        return root.getCompound("SEC_PlayerCompanionBrain");
    }

    static boolean incapacitated(CompanionPlayer bot) {
        return REVIVAL && (HardcoreRevival.getRevivalData(bot).isKnockedOut() || HardcoreRevival.getManager().isRescuing(bot));
    }

    static boolean hasCombatLook(CompanionPlayer bot) {
        return memory(bot).getLong("LookUntil") >= bot.serverLevel().getGameTime();
    }

    static void defeated(CompanionPlayer bot, SiegeCompanions.Bot entry, LivingEntity target) {
        var brain = memory(bot);
        brain.putInt("Kills", brain.getInt("Kills") + 1);
        SiegeCompanions.give(bot, new ItemStack(Items.EMERALD));
        SiegeCompanions.log(bot, entry, "Defeated " + target.getName().getString() + " / earned 1 emerald");
        if (bot.getRandom().nextInt(3) == 0) comment(bot, brain, target.getName().getString(),
                List.of("Got %s.", "%s is out of the fight.", "That takes care of %s.", "The lane's clear where %s was."));
    }

    static void think(CompanionPlayer bot, SiegeCompanions.Bot entry, ServerPlayer owner) {
        if (!bot.isAlive() || bot.isCreative() || bot.isSpectator() || bot.isPassenger()) return;
        var level = bot.serverLevel();
        long now = level.getGameTime();
        var data = memory(bot);
        if (REVIVAL && HardcoreRevival.getRevivalData(bot).isKnockedOut()) {
            bot.stopWalking();
            if (!data.getBoolean("ReportedDown")) {
                data.putBoolean("ReportedDown", true);
                SiegeCompanions.log(bot, entry, "Knocked out / can be rescued");
                chat(bot, "I'm down. Wait until the lane is clear before coming over.");
            }
            return;
        }
        if (data.getBoolean("ReportedDown")) {
            data.remove("ReportedDown");
            SiegeCompanions.log(bot, entry, "Revived and back on duty");
        }
        if (level != bot.getServer().overworld()) { bot.stopWalking(); return; }
        equipTotem(bot, entry);
        if (owner == null || owner.serverLevel() != level || owner.isSpectator()) {
            data.putString("Task", "Waiting for owner");
            bot.stopWalking();
            bot.stopUsingItem();
            return;
        }
        var map = CompanionObjectives.sites(level);
        var urgentKing = CompanionObjectives.urgentKing(bot, map);
        LivingEntity target = enemy(bot, data, now, urgentKing);
        if (REVIVAL && rescue(bot, entry, target, data)) { data.putString("Task", "Rescuing an ally"); return; }
        if (io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(bot).isCasting()) {
            if (target != null && !data.getBoolean("SelfCast")) bot.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            return;
        }
        if (bot.isUsingItem() && (bot.getUseItem().isEdible() || bot.getUseItem().is(Items.MILK_BUCKET)
                || bot.getUseItem().is(Items.POTION))) return;
        if (recover(bot, entry, target, data, now)) return;
        if (urgentKing != null && bot.distanceToSqr(urgentKing) > 14 * 14) {
            if (bot.isUsingItem()) bot.stopUsingItem();
            bot.walkTo(urgentKing.blockPosition());
            data.putString("Task", "Rushing to protect the King");
            talk(bot, "king", urgentKing.getName().getString());
            return;
        }
        if (!bot.isUsingItem() && now >= data.getLong("DrinkAt") && (target == null || bot.distanceToSqr(target) > 81)) {
            data.putLong("DrinkAt", now + 20);
            boolean cleanse = CompanionSupplies.needsMilk(bot);
            int drink = find(bot.getInventory(), item -> cleanse ? item.is(Items.MILK_BUCKET)
                    : CompanionSupplies.helpfulPotion(bot, item, target != null));
            if (drink >= 0) {
                bot.stopWalking();
                select(bot, drink);
                bot.startUsingItem(InteractionHand.MAIN_HAND);
                data.putLong("DrinkAt", now + 100);
                SiegeCompanions.log(bot, entry, "Drinking " + bot.getMainHandItem().getHoverName().getString());
                return;
            }
        }
        if (bot.getFoodData().getFoodLevel() <= 15 && (target == null || bot.distanceToSqr(target) > 64)) {
            int food = find(bot.getInventory(), ItemStack::isEdible);
            if (food >= 0) {
                bot.stopWalking();
                select(bot, food);
                bot.startUsingItem(InteractionHand.MAIN_HAND);
                SiegeCompanions.log(bot, entry, "Eating " + bot.getMainHandItem().getHoverName().getString());
                return;
            }
        }
        if (now >= data.getLong("TrainingAt") && !bot.isUsingItem()) {
            data.putLong("TrainingAt", now + 20);
            train(bot, entry, SkillTreeServer.readState(bot));
        }
        if (target != null) { data.putString("Task", "Fighting " + target.getName().getString()); fight(bot, entry, target, owner, data, now); return; }
        if (BETTER_COMBAT) CompanionBetterCombat.cancel(bot);
        if (bot.isUsingItem()) bot.stopUsingItem();
        if (CompanionObjectives.deliver(bot, entry, owner)) { data.putString("Task", "Bringing the requested item"); return; }
        if (urgentKing != null) { data.putString("Task", "Holding near the King"); bot.walkTo(urgentKing.blockPosition()); return; }
        if (bot.paused()) return;
        boolean errand = data.getLong("SupplyWalkUntil") > now;
        if (now >= data.getLong("MaintenanceAt")) {
            data.putLong("MaintenanceAt", now + 20);
            data.remove("SupplyWalkUntil");
            if (CompanionSupplies.unpack(bot, entry)) {
                data.putString("Task", "Opening a gearbox");
                if (!data.contains("SupplyWalkUntil")) bot.pause(18);
                return;
            }
            if (CompanionSupplies.equip(bot, entry)) {
                bot.pause(10);
                return;
            }
            if (bot.getInventory().getFreeSlot() < 0 && CompanionWorkshop.storage(bot, entry)) return;
            if (upgrade(bot, entry)) {
                data.putString("Task", "Upgrading class or skills");
                bot.pause(18);
                return;
            }
            data.putString("Task", "Checking supplies");
            if (CompanionSupplies.manage(bot, entry, owner)) {
                if (!data.contains("SupplyWalkUntil")) bot.pause(20 + bot.getRandom().nextInt(16));
                return;
            }
        } else if (errand) return;
        if (!entry.free && bot.distanceToSqr(owner) > 19 * 19) {
            data.putString("Task", "Catching up with " + owner.getName().getString());
            bot.walkTo(owner.blockPosition());
            return;
        }
        if (entry.free && CompanionObjectives.hunt(bot, map)) return;
        var home = entry.free ? CompanionObjectives.defensePosition(bot, entry, map) : owner.blockPosition();
        data.putString("Task", entry.free ? (map.gate() == null ? "Holding the inner defense" : "Guarding the gate") : "Following " + owner.getName().getString());
        if (home != null && !bot.blockPosition().closerThan(home, entry.free ? 3 : 7)) bot.walkTo(home);
        else {
            bot.stopWalking();
            if (now >= data.getLong("IdleAt")) {
                data.putLong("IdleAt", now + 20 * 90 + bot.getRandom().nextInt(800));
                talk(bot, entry.free ? "guard" : "follow", owner.getName().getString());
            }
        }
    }

    private static LivingEntity enemy(CompanionPlayer bot, CompoundTag data, long now, LivingEntity king) {
        if (now >= data.getLong("ScanAt")) {
            data.putLong("ScanAt", now + 15);
            var best = bot.serverLevel().getEntitiesOfClass(LivingEntity.class, bot.getBoundingBox().inflate(24, 7, 24),
                            entity -> entity.isAlive() && entity.getTags().contains("PVEEnemy") && !bot.blocked(entity.blockPosition()))
                    .stream().filter(bot::hasLineOfSight)
                    .min(Comparator.comparingDouble(entity -> bot.distanceToSqr(entity) + (king == null ? 0 : king.distanceToSqr(entity) * 3)));
            if (best.isPresent()) data.putUUID("CombatTarget", best.get().getUUID());
            else data.remove("CombatTarget");
        }
        return data.hasUUID("CombatTarget") && bot.serverLevel().getEntity(data.getUUID("CombatTarget")) instanceof LivingEntity target
                && target.isAlive() && target.getTags().contains("PVEEnemy") && bot.distanceToSqr(target) < 30 * 30 ? target : null;
    }

    private static boolean rescue(CompanionPlayer bot, SiegeCompanions.Bot entry, LivingEntity threat, CompoundTag data) {
        var revival = HardcoreRevival.getRevivalData(bot);
        var manager = HardcoreRevival.getManager();
        boolean safe = bot.getHealth() > bot.getMaxHealth() * .36 && (threat == null || bot.distanceToSqr(threat) > 81);
        if (revival.getRescueTarget() != null) {
            bot.stopWalking();
            if (!safe) {
                manager.abortRescue(bot);
                bot.setShiftKeyDown(false);
                SiegeCompanions.log(bot, entry, "Interrupted rescue / enemies too close");
            }
            return true;
        }
        if (data.hasUUID("RescueAttempt")) {
            var previous = bot.serverLevel().getPlayerByUUID(data.getUUID("RescueAttempt"));
            if (previous != null && previous.isAlive() && !HardcoreRevival.getRevivalData(previous).isKnockedOut()) {
                SiegeCompanions.log(bot, entry, "Rescued " + previous.getName().getString());
            }
            data.remove("RescueAttempt");
            bot.setShiftKeyDown(false);
        }
        if (!safe) return false;
        var target = bot.serverLevel().players().stream().filter(other -> other != bot && other.isAlive()
                        && bot.distanceToSqr(other) < 32 * 32 && (other.getUUID().equals(entry.owner) || bot.isAlliedTo(other))
                        && HardcoreRevival.getRevivalData(other).isKnockedOut())
                .min(Comparator.comparingDouble(bot::distanceToSqr)).orElse(null);
        if (target == null || bot.blocked(target.blockPosition()) || !bot.serverLevel().getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(7,4,7), e -> e.isAlive() && e.getTags().contains("PVEEnemy")).isEmpty()) return false;
        double range = HardcoreRevivalConfig.getActive().rescueDistance;
        if (bot.distanceToSqr(target) > range * range || !bot.hasLineOfSight(target)) {
            bot.walkTo(target.blockPosition());
            return true;
        }
        bot.stopWalking();
        bot.stopUsingItem();
        bot.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        bot.setShiftKeyDown(true);
        bot.swing(InteractionHand.MAIN_HAND, true);
        manager.startRescue(bot, target);
        if (revival.getRescueTarget() == target) {
            data.putUUID("RescueAttempt", target.getUUID());
            SiegeCompanions.log(bot, entry, "Started rescuing " + target.getName().getString());
            chat(bot, "Hold on, " + target.getName().getString() + ". I've got you.");
            return true;
        }
        bot.setShiftKeyDown(false);
        return false;
    }

    private static void equipTotem(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        if (bot.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        int slot = find(bot.getInventory(), stack -> stack.is(Items.TOTEM_OF_UNDYING));
        if (slot < 0) return;
        var inventory = bot.getInventory();
        var old = bot.getOffhandItem();
        bot.setItemSlot(EquipmentSlot.OFFHAND, inventory.getItem(slot));
        inventory.setItem(slot, old);
        SiegeCompanions.log(bot, entry, "Equipped Totem of Undying in off-hand");
    }

    private static void fight(CompanionPlayer bot, SiegeCompanions.Bot entry, LivingEntity target, ServerPlayer owner, CompoundTag data, long now) {
        boolean see = bot.hasLineOfSight(target);
        double range = bot.distanceToSqr(target);
        if (see) {
            bot.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            data.putLong("LookUntil", now + 7);
            if (!data.hasUUID("LastCalledEnemy") || !data.getUUID("LastCalledEnemy").equals(target.getUUID())) {
                data.putUUID("LastCalledEnemy", target.getUUID());
                talk(bot, "contact", target.getName().getString());
            }
        }
        if (BETTER_COMBAT && CompanionBetterCombat.finishWindup(bot, now)) return;
        if (see && !bot.isUsingItem() && now >= data.getLong("SkillAt") && range < 256) {
            data.putLong("SkillAt", now + 10);
            int group = bot.serverLevel().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(5, 3, 5),
                    mob -> mob.isAlive() && mob.getTags().contains("PVEEnemy")).size();
            var cast = CombatAbilities.companionCast(bot, target, owner, group);
            if (!cast.isBlank()) {
                SiegeCompanions.log(bot, entry, "Skill / " + cast);
                talk(bot, "skill", cast);
                bot.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            }
        }
        boolean castingClass = caster(entry);
        int heldBook = castingClass ? bestBook(bot.getInventory()) : -1;
        if (heldBook >= 0 && !bot.isUsingItem()) select(bot, heldBook);
        if (see && !bot.isUsingItem() && now >= data.getLong("SpellAt") && (castingClass || range > 25) && range < 576
                && trySpell(bot, entry, data, now, false)) return;
        boolean ranged = entry.path.equals("archer") || castingClass;
        int bow = entry.path.equals("archer") ? CompanionSupplies.bestRanged(bot.getInventory()) : -1;
        boolean ammo = bow >= 0 && find(bot.getInventory(), stack -> stack.is(ItemTags.ARROWS)) >= 0;
        if (ranged && (entry.free || castingClass) && range < 20 && (ammo || heldBook >= 0)) {
            Vec3 away = bot.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(6);
            var pos = CompanionObjectives.safeFeet(bot.serverLevel(), net.minecraft.core.BlockPos.containing(bot.position().add(away)), 2);
            if (!pos.equals(bot.blockPosition())) bot.walkTo(pos);
            if (range > 7) return;
        }
        if (bow >= 0 && see && range > 20 && range < 441 && (ammo || net.minecraft.world.item.CrossbowItem.isCharged(bot.getInventory().getItem(bow)))) {
            bot.stopWalking();
            double rangeBlocks = Math.sqrt(range);
            Vec3 lead = target.getEyePosition().add(target.getDeltaMovement().multiply(1, .3, 1).scale(Math.min(7, rangeBlocks / 3)))
                    .add(0, .003 * range, 0);
            bot.lookAt(EntityAnchorArgument.Anchor.EYES, lead);
            if (!bot.isUsingItem()) {
                select(bot, bow);
                if (bot.getMainHandItem().getItem() instanceof net.minecraft.world.item.CrossbowItem
                        && net.minecraft.world.item.CrossbowItem.isCharged(bot.getMainHandItem())) {
                    bot.gameMode.useItem(bot, bot.level(), bot.getMainHandItem(), InteractionHand.MAIN_HAND);
                } else bot.startUsingItem(InteractionHand.MAIN_HAND);
            } else if (bot.getUseItem().getItem() instanceof BowItem && bot.getTicksUsingItem() >= 20
                    || bot.getUseItem().getItem() instanceof net.minecraft.world.item.CrossbowItem
                    && bot.getTicksUsingItem() >= net.minecraft.world.item.CrossbowItem.getChargeDuration(bot.getUseItem())) bot.releaseUsingItem();
            return;
        }
        if (bot.isUsingItem() && (bot.getUseItem().getItem() instanceof BowItem || bot.getUseItem().getItem() instanceof net.minecraft.world.item.CrossbowItem)) bot.stopUsingItem();
        if (heldBook >= 0 && see && range <= 324 && range > 7 && now < data.getLong("CastingRangeUntil")) {
            bot.stopWalking();
            return;
        }
        if (!see || range > 64) { bot.walkTo(target.blockPosition()); return; }
        int weapon = CompanionSupplies.bestWeapon(bot.getInventory());
        if (weapon >= 0) select(bot, weapon);
        double reach = BETTER_COMBAT ? CompanionBetterCombat.reach(bot) : Math.sqrt(7);
        if (range > reach * reach) { bot.walkTo(target.blockPosition()); return; }
        bot.stopWalking();
        if (bot.getAttackStrengthScale(.5F) < .95F) return;
        long jumpWindow = data.getLong("CritUntil");
        if (now < jumpWindow && bot.getDeltaMovement().y >= -.03 && !bot.onGround()) return;
        var equipped = SkillTreeServer.equippedPassives(bot);
        boolean sneakCrit = SNEAK_CRIT.stream().anyMatch(id -> equipped.contains(id) && CombatAbilities.available(bot, id));
        boolean standingCrit = STANDING_CRIT.stream().anyMatch(id -> equipped.contains(id) && CombatAbilities.available(bot, id));
        if (now >= data.getLong("CritTryAt") && bot.onGround() && (sneakCrit || standingCrit)) {
            data.putLong("CritTryAt", now + 44);
            data.putLong("CritUntil", now + 17);
            bot.jumpForStrike();
            return;
        }
        boolean sneak = sneakCrit || !standingCrit && SNEAK_HIT.stream().anyMatch(id ->
                equipped.contains(id) && CombatAbilities.available(bot, id));
        if (BETTER_COMBAT && CompanionBetterCombat.begin(bot, target, now, sneak)) return;
        bot.setShiftKeyDown(sneak);
        try {
            bot.swing(InteractionHand.MAIN_HAND, true);
            bot.attack(target);
        } finally {
            bot.setShiftKeyDown(false);
        }
    }

    static boolean caster(SiegeCompanions.Bot entry) {
        return entry.path.equals("mage") || entry.path.equals("creature");
    }

    static int bestBook(Inventory inv) {
        int best = -1, high = -1;
        for (int i = 0; i < 36; i++) {
            var item = inv.getItem(i);
            if (!(item.getItem() instanceof io.redspace.ironsspellbooks.item.SpellBook book)) continue;
            int score = Math.min(20, book.getMaxSpellSlots());
            if (ISpellContainer.isSpellContainer(item)) {
                for (var slot : ISpellContainer.get(item).getActiveSpells()) score += 32 + slot.spellData().getLevel() * 12;
            }
            if (score > high || score == high && inv.selected == i) { best = i; high = score; }
        }
        return best;
    }

    private static final java.util.Set<String> HEALS = java.util.Set.of("heal", "greater_heal", "healing_circle",
            "healing_aura", "healing_touch", "minor_heal", "regeneration", "healing_wave");
    private static final java.util.Set<String> ATTACKS = java.util.Set.of("sunbeam", "guiding_bolt", "wisp", "divine_smite",
            "magic_arrow", "arrow_volley", "psychic_bolt", "firebolt", "fireball", "magic_missile", "ray_of_frost",
            "icicle", "lightning_bolt", "chain_lightning", "blood_slash", "poison_arrow", "eldritch_blast", "sonic_boom",
            "fire_breath", "fire_bomb", "magma_bomb", "ice_spike", "ice_block", "cone_of_cold", "blizzard", "lightning_lance",
            "ball_lightning", "blood_needle", "blood_slash_spell", "acid_orb", "fang_strike", "evoker_fangs", "starfall",
            "black_hole", "dragon_breath", "scorch", "lob_creeper", "raise_dead", "summon_vex", "summon_horseman");

    static boolean trySpell(CompanionPlayer bot, SiegeCompanions.Bot entry, CompoundTag data, long now, boolean heal) {
        data.putLong(heal ? "HealAt" : "SpellAt", now + 20);
        var inv = bot.getInventory();
        int preferred = bestBook(inv);
        if (preferred < 0) return false;
        record Choice(ItemStack book, io.redspace.ironsspellbooks.api.spells.SpellData spell, int score) {}
        var options = new java.util.ArrayList<Choice>();
        for (int i = 0; i < 36; i++) {
            var book = inv.getItem(i);
            if (!(book.getItem() instanceof io.redspace.ironsspellbooks.item.SpellBook) || !ISpellContainer.isSpellContainer(book)) continue;
            for (var slot : ISpellContainer.get(book).getActiveSpells()) {
                var sd = slot.spellData();
                String id = sd.getSpell().getSpellResource().getPath();
                if (!(heal ? HEALS : ATTACKS).contains(id)) continue;
                options.add(new Choice(book, sd, sd.getLevel() * 4 + (preferred == i ? 3 : 0)
                        - (id.equals(data.getString("LastSpell")) ? 5 : 0)));
            }
        }
        options.sort(Comparator.comparingInt(Choice::score).reversed());
        for (var option : options) {
            var spell = option.spell().getSpell();
            int level = option.spell().getLevel();
            var magic = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(bot);
            if (!spell.canBeCastedBy(level, CastSource.SPELLBOOK, magic, bot).isSuccess()) continue;
            int index = find(inv, stack -> stack == option.book());
            if (index < 0) continue;
            select(bot, index);
            if (heal) bot.setXRot(88);
            if (!spell.attemptInitiateCast(option.book(), level, bot.level(), bot, CastSource.SPELLBOOK, true, "")) continue;
            bot.stopWalking();
            data.putBoolean("SelfCast", heal);
            data.putString("LastSpell", spell.getSpellResource().getPath());
            data.putLong(heal ? "HealAt" : "SpellAt", now + (heal ? 50 : 26));
            data.putLong("CastingRangeUntil", now + spell.getEffectiveCastTime(level, bot) + 35);
            SiegeCompanions.log(bot, entry, "Cast " + spell.getSpellResource() + " Lv." + level);
            return true;
        }
        return false;
    }

    static boolean recover(CompanionPlayer bot, SiegeCompanions.Bot entry, LivingEntity enemy, CompoundTag data, long now) {
        float ratio = bot.getHealth() / bot.getMaxHealth();
        boolean retreat = now < data.getLong("RecoverUntil") && ratio < .70F;
        if (!retreat && ratio > .42F) return false;
        var level = bot.serverLevel();
        if (!retreat && enemy != null && now >= data.getLong("RegroupAt")) {
            var danger = level.getEntitiesOfClass(LivingEntity.class, bot.getBoundingBox().inflate(11, 5, 11),
                    e -> e.isAlive() && e.getTags().contains("PVEEnemy"));
            if (danger.size() >= 2 || ratio <= .24F) {
                data.putLong("RecoverUntil", now + 120);
                data.putLong("RegroupAt", now + 175);
                data.remove("RetreatPoint");
                if (BETTER_COMBAT) CompanionBetterCombat.cancel(bot);
                if (bot.isUsingItem()) bot.stopUsingItem();
                retreat = true;
            }
        }
        boolean safe = enemy == null || bot.distanceToSqr(enemy) >= 64;
        if (retreat && !safe) {
            var pos = net.minecraft.core.BlockPos.of(data.getLong("RetreatPoint"));
            if (!data.contains("RetreatPoint") || bot.blocked(pos) || bot.blockPosition().closerThan(pos, 2) || enemy.blockPosition().closerThan(pos, 5)) {
                var away = bot.position().subtract(enemy.position()).multiply(1,0,1).normalize().scale(11);
                double best = -1;
                var nearby = level.getEntitiesOfClass(LivingEntity.class, bot.getBoundingBox().inflate(21, 5, 21),
                        e -> e.isAlive() && e.getTags().contains("PVEEnemy"));
                for (int i = -3; i <= 3; i++) {
                    var trial = CompanionObjectives.safeFeet(level, net.minecraft.core.BlockPos.containing(bot.position().add(away.yRot(i * .52F))), 2);
                    if (bot.blocked(trial) || !level.hasChunkAt(trial) || !level.getBlockState(trial.below()).isFaceSturdy(level, trial.below(), net.minecraft.core.Direction.UP)
                            || !level.getFluidState(trial).isEmpty() || !level.getBlockState(trial).getCollisionShape(level, trial).isEmpty()) continue;
                    double score = enemy.blockPosition().distSqr(trial);
                    for (var danger : nearby) score = Math.min(score, danger.blockPosition().distSqr(trial));
                    if (score > best) { best = score; pos = trial; }
                }
                if (best >= 0) data.putLong("RetreatPoint", pos.asLong());
            }
            if (data.contains("RetreatPoint")) {
                bot.walkTo(pos);
                data.putString("Task", "Retreating to recover");
                return true;
            }
        }
        if (!safe || bot.isUsingItem()) return false;
        if (now >= data.getLong("HealAt") && trySpell(bot, entry, data, now, true)) {
            data.putString("Task", "Casting a healing spell");
            return true;
        }
        if (!retreat) return false;
        int supply = find(bot.getInventory(), stack -> CompanionSupplies.helpfulPotion(bot, stack, false));
        if (supply < 0) supply = find(bot.getInventory(), stack -> stack.isEdible() && bot.canEat(stack.getItem().getFoodProperties().canAlwaysEat()));
        if (supply < 0 && bot.getFoodData().getFoodLevel() < 18) return false;
        bot.stopWalking();
        data.putString("Task", "Recovering before rejoining combat");
        if (supply >= 0) {
            select(bot, supply);
            bot.startUsingItem(InteractionHand.MAIN_HAND);
        }
        return true;
    }

    static boolean progress(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        return upgrade(bot, entry) || train(bot, entry, SkillTreeServer.readState(bot));
    }

    private static boolean upgrade(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var progression = ClassProgressionServer.progressionView(bot);
        var tiers = SubclassCatalog.TIERS;
        int next = progression.highestClaimed() + 1;
        int emeralds = bot.getInventory().countItem(Items.EMERALD) + 9 * bot.getInventory().countItem(Items.EMERALD_BLOCK);
        var brain = memory(bot);
        brain.putInt("BudgetTier", next);
        brain.putInt("RankCost", next < tiers.size() ? ClassDataLoader.get().costs.getOrDefault(tiers.get(next), 0) : 0);
        brain.putString("RankName", next < tiers.size() ? tiers.get(next) : "");
        if (next < tiers.size()) {
            String tier = tiers.get(next);
            int price = ClassDataLoader.get().costs.getOrDefault(tier, 0);
            if ((next == 0 || emeralds >= price) && bot.getInventory().getFreeSlot() >= 0 && !memory(bot).contains("PlacedGearbox")) {
                String path = progression.path().isEmpty() ? entry.path : progression.path();
                String affinity = progression.affinity();
                int seed = bot.getUUID().hashCode();
                if (path.equals("mage") && affinity.isEmpty()) affinity = pick(List.of("fire", "ice", "lightning", "blood", "holy", "ender"), seed);
                String base = progression.base().isBlank() ? pick(SubclassCatalog.startingBases(path, affinity).keySet().stream().sorted().toList(), seed) : progression.base();
                String specialty = progression.specialty();
                if (next == 2 && specialty.isBlank()) specialty = pick(SubclassCatalog.specializations(path, base, affinity).keySet().stream().sorted().toList(), seed);
                if (!base.isBlank() && (next < 2 || !specialty.isBlank())) {
                    ClassProgressionServer.selectClass(bot, path, tier, "", true, base, specialty, affinity);
                    if (ClassProgressionServer.progressionView(bot).highestClaimed() == next) {
                        CompanionBudget.promoted(brain, next);
                        String title = SubclassCatalog.activeTitle(path, base, specialty, affinity);
                        SiegeCompanions.log(bot, entry, "Claimed Rank " + tier + " / " + title + " / " + price + " emeralds");
                        chat(bot, "Rank " + tier + " secured. I'm going with " + title + ".");
                        return true;
                    }
                }
            }
        }
        if (!progression.specialty().isBlank() && emeralds > 0 && (next >= tiers.size()
                || !brain.getBoolean("SkillBought") && brain.getBoolean("ProjectBought") && emeralds < brain.getInt("RankCost") / 2)) {
            for (int slot = 0; slot < SkillUpgrades.slots(progression.specialty()); slot++) {
                int skillLevel = SkillUpgrades.level(progression.upgrades(), slot, progression.specialty());
                int required = SkillUpgrades.requiredTier(skillLevel, slot, progression.specialty());
                if (required < 0 || progression.highestClaimed() < required || emeralds < SkillUpgrades.price(skillLevel)) continue;
                ClassProgressionServer.upgradeSkill(bot, slot, skillLevel, progression.specialty());
                if (ClassProgressionServer.progressionView(bot).upgrades() != progression.upgrades()) {
                    brain.putBoolean("SkillBought", true);
                    SiegeCompanions.log(bot, entry, "Upgraded specialization slot " + (slot + 1) + " to level " + (skillLevel + 1));
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean train(CompanionPlayer bot, SiegeCompanions.Bot entry,
                                 com.rabpitz.classskilltree.data.SkillTreeState tree) {
        if (tree.path.isBlank()) return false;
        int capacity = tree.path.equals("creature") ? 2 : 3;
        int seed = bot.getUUID().hashCode();
        if (tree.points <= 0 && tree.equippedPassives.size() >= capacity) return false;
        var preferred = prioritySkills(tree.path, seed);
        var choices = SkillTreeDefinitions.passivesForPath(tree.path).stream()
                .filter(passive -> !SkillTreeDefinitions.isSecretPassiveNode(passive.id())
                        || tree.secretTechniques.contains(passive.id()) || tree.unlocked.contains(passive.id()))
                .sorted(Comparator.comparingInt(passive -> {
                    int order = preferred.indexOf(passive.id());
                    if (order == 0) return -100;
                    if (order > 0) return -40;
                    return Math.floorMod(passive.id().hashCode() ^ seed, 25)
                            + (com.rabpitz.classskilltree.data.CombatAbilityCatalog.armed(passive) ? 0 : 12);
                })).toList();
        var build = choices.stream().limit(capacity).map(passive -> passive.id()).toList();
        if (tree.equippedPassives.size() < capacity) {
            for (var passive : choices) {
                if (!tree.unlocked.contains(passive.id()) || tree.equippedPassives.contains(passive.id())
                        || !build.contains(passive.id()) && tree.equippedPassives.size() > 0) continue;
                SkillTreeServer.togglePassive(bot, passive.id());
                if (SkillTreeServer.equippedPassives(bot).contains(passive.id())) {
                    SiegeCompanions.log(bot, entry, "Equipped " + passive.title());
                    return true;
                }
            }
        } else {
            for (String desired : build) {
                if (!tree.unlocked.contains(desired) || tree.equippedPassives.contains(desired)) continue;
                var spare = tree.equippedPassives.stream()
                        .filter(id -> !build.contains(id) && !id.equals("warrior_aldous_passive")).findFirst().orElse(null);
                if (spare == null) break;
                SkillTreeServer.togglePassive(bot, spare);
                SkillTreeServer.togglePassive(bot, desired);
                if (SkillTreeServer.equippedPassives(bot).contains(desired)) {
                    SiegeCompanions.log(bot, entry, "Changed skill loadout / " + SkillTreeDefinitions.passive(desired).orElseThrow().title());
                    return true;
                }
                SkillTreeServer.togglePassive(bot, spare);
            }
        }
        if (tree.points <= 0) return false;
        var focus = treeFocus(tree, build);
        // Reserve points for the cheapest reachable technique, spend the rest on attributes.
        int reserve = SkillTreeDefinitions.nodesForPath(tree.path).stream()
                .filter(n -> focus.contains(n.id()) && tree.unlocked.containsAll(n.parents()))
                .mapToInt(n -> n.cost()).min().orElse(0);
        var node = SkillTreeDefinitions.nodesForPath(tree.path).stream()
                .filter(n -> !n.isRoot() && n.cost() <= tree.points && tree.unlocked.containsAll(n.parents())
                        && !tree.unlocked.contains(n.id()) && (focus.contains(n.id()) || n.cost() <= tree.points - reserve)
                        && (!SkillTreeDefinitions.isSecretPassiveNode(n.id()) || tree.secretTechniques.contains(n.id())))
                .min(Comparator.comparingInt(n -> (build.contains(n.id()) ? -80 : focus.contains(n.id()) ? -40 : 0) + n.cost()
                        + Math.floorMod(n.id().hashCode() ^ seed, 7))).orElse(null);
        if (node == null) return false;
        SkillTreeServer.unlock(bot, node.id());
        if (!SkillTreeServer.readState(bot).unlocked.contains(node.id())) return false;
        SiegeCompanions.log(bot, entry, "Unlocked skill node " + node.title());
        return true;
    }

    private static List<String> prioritySkills(String path, int seed) {
        boolean alternate = (seed & 1) != 0;
        return switch (path) {
            case "warrior" -> alternate
                    ? List.of("warrior_kingdom_emperor_passive", "warrior_castle_rook_passive", SkillTreeDefinitions.SHIELD_RELAY)
                    : List.of("warrior_heaven_splitter_passive", "warrior_blade_colossus_passive", SkillTreeDefinitions.SHIELD_RELAY);
            case "archer" -> List.of("archer_heavenly_pin_passive", "archer_fire_work_show_passive");
            case "mage" -> List.of(SkillTreeDefinitions.RIFT_CONVERGENCE, SkillTreeDefinitions.SPELL_IMBUE);
            case "rogue" -> alternate ? List.of("rogue_dazzling_cut_passive", "rogue_final_whisper_passive", "rogue_thunder_bite_passive")
                    : List.of("rogue_thorned_rose_passive", "rogue_kill_contract_passive");
            default -> List.of();
        };
    }

    private static java.util.Set<String> treeFocus(com.rabpitz.classskilltree.data.SkillTreeState tree, List<String> build) {
        var focus = new java.util.HashSet<String>();
        var pending = new java.util.ArrayDeque<String>(build);
        while (!pending.isEmpty()) {
            String id = pending.removeFirst();
            if (tree.unlocked.contains(id) || SkillTreeDefinitions.isSecretPassiveNode(id) && !tree.secretTechniques.contains(id) || !focus.add(id)) continue;
            SkillTreeDefinitions.node(id).ifPresent(node -> pending.addAll(node.parents()));
        }
        return focus;
    }

    private static String pick(List<String> options, int seed) {
        return options.isEmpty() ? "" : options.get(Math.floorMod(seed, options.size()));
    }

    static int find(Inventory inventory, Predicate<ItemStack> match) {
        for (int i = 0; i < 36; i++) if (!inventory.getItem(i).isEmpty() && match.test(inventory.getItem(i))) return i;
        return -1;
    }

    static void select(CompanionPlayer bot, int index) {
        var inv = bot.getInventory();
        if (index < 9) inv.selected = index;
        else {
            var previous = inv.getSelected();
            inv.setItem(inv.selected, inv.getItem(index));
            inv.setItem(index, previous);
        }
    }

    private static void chat(CompanionPlayer bot, String message) {
        var text = Component.literal("[BOT] " + bot.getName().getString() + ": ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(message).withStyle(ChatFormatting.WHITE));
        for (var viewer : bot.serverLevel().players()) if (!(viewer instanceof CompanionPlayer) && viewer.distanceToSqr(bot) < 48 * 48) viewer.sendSystemMessage(text);
    }

    private static void comment(CompanionPlayer bot, CompoundTag data, String target, List<String> lines) {
        long now = bot.serverLevel().getGameTime();
        if (now < data.getLong("ChatterAt")) return;
        data.putLong("ChatterAt", now + 260 + bot.getRandom().nextInt(200));
        chat(bot, lines.get(bot.getRandom().nextInt(lines.size())).formatted(target));
    }

    static void talk(CompanionPlayer bot, String scene, String subject) {
        var data = memory(bot);
        long now = bot.serverLevel().getGameTime();
        if (now < data.getLong("ChatterAt")) return;
        data.putLong("ChatterAt", now + 180 + bot.getRandom().nextInt(180));
        chat(bot, CompanionDialogue.line(bot.getRandom(), scene, subject));
    }
}
