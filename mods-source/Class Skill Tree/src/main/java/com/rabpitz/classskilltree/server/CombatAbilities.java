package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Ability;
import com.rabpitz.classskilltree.data.CombatChoreography;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.data.SkillEvolution;
import com.rabpitz.classskilltree.data.SpecializationDamage;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.network.CombatPackets.Slot;
import com.rabpitz.classskilltree.network.CombatPackets.State;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class CombatAbilities {
    private static final String SAVE = "PveCombatCooldowns";
    private static final String BALANCED_COOLDOWNS = "ShorterSpecializationCooldowns";
    private static final int ARENA_CAST_LIMIT = 16;
    private static final int TARGET_LIMIT = 12;
    private static final int VIEW_RANGE = 56;
    private static final int HOLY_SLASH_RANGE = 10;
    private static final int JUDGMENT_HALF_WIDTH = 8;
    private static final int JUDGMENT_LIFT_CAP = 24;
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final Map<ServerLevel, Integer> CAST_COUNTS = new HashMap<>();
    private static final Slot LOCKED = new Slot("", State.LOCKED, 0, 0, 0, 0, 0);
    private static final Slot EMPTY = new Slot("", State.EMPTY, 0, 0, 0, 0, 0);
    private static final Slot[] START_SLOTS = { LOCKED, LOCKED, LOCKED, EMPTY, EMPTY, EMPTY };
    private static int nextId;
    private static int generatedDamage;
    private static final ThreadLocal<Cast> SOUND_CAST = new ThreadLocal<>();
    private static int generatedPhysicalDamage;

    private CombatAbilities() {}

    public static void equipmentChanged(ServerPlayer player, List<String> equipment) {
        Session session = session(player);
        if (session.equipment.equals(equipment)) return;
        session.equipment = List.copyOf(equipment);
        session.arms.keySet().removeIf(id -> !equipment.contains(id));
        session.dirty = true;
    }

    public static boolean available(ServerPlayer player, String id) {
        if (!CombatTreeRules.armable(id) && !id.equals("rogue_kill_contract_passive"))
            return true;
        Session session = SESSIONS.get(player.getUUID());
        return session != null && session.arms.containsKey(id);
    }

    static boolean hasEquipped(ServerPlayer player, String id) {
        Session session = SESSIONS.get(player.getUUID());
        return session != null && session.lastRefresh != Long.MIN_VALUE
                ? session.equipment.contains(id) : SkillTreeServer.hasEquippedPassive(player, id);
    }

    public static void requestHud(ServerPlayer player) {
        Session s = session(player);
        long now = player.serverLevel().getGameTime();
        if (now < s.nextHudRequest) return;
        s.nextHudRequest = now + 20;
        refresh(player, s, now);
        s.dirty = true;
    }

    public static void press(ServerPlayer player, int slot) {
        press(player, slot, 0);
    }

    public record CompanionSlot(String name, Slot hud) {}

    public static List<CompanionSlot> companionSkills(ServerPlayer player) {
        var session = session(player);
        long now = player.serverLevel().getGameTime();
        refresh(player, session, now);
        var creature = CreatureCombat.hud(player);
        var slots = creature.isEmpty() ? List.of(buildHudSlots(player, session, now)) : creature;
        int standard = creature.isEmpty() ? 3 : 4;
        var result = new ArrayList<CompanionSlot>(slots.size());
        for (int i = 0; i < slots.size(); i++) {
            String name;
            if (i < standard) name = creature.isEmpty() ? i < session.kit.size() ? session.kit.get(i).name() : "Locked"
                    : com.rabpitz.classskilltree.data.CreatureSkills.skillName(CreatureCombat.form(player), i);
            else name = i - standard < session.equipment.size() ? SkillTreeDefinitions.passive(session.equipment.get(i - standard))
                    .map(passive -> passive.title()).orElse("Empty") : "Empty";
            result.add(new CompanionSlot(name, slots.get(i)));
        }
        return result;
    }

    public static String companionCast(ServerPlayer player, LivingEntity target, LivingEntity ally, int nearbyEnemies) {
        if (!eligible(player)) return "";
        var s = session(player);
        long now = player.serverLevel().getGameTime();
        if (now < s.nextInput) return "";
        refresh(player, s, now);
        double distance = player.distanceToSqr(target);
        for (int slot = 0; slot < s.kit.size(); slot++) {
            var cast = s.casts[slot];
            if (cast == null || cast.recast || now < cast.start + 14 || now >= cast.end - 2) continue;
            String description = cast.ability.description().toLowerCase(java.util.Locale.ROOT);
            if (!description.contains("recast") && !description.contains("press again") && !description.contains("press the skill again")) continue;
            if (cast.redesign != null && (cast.redesign.recast || cast.redesign.close || now < cast.redesign.next)) continue;
            press(player, slot);
            if (cast.recast || cast.redesign != null && (cast.redesign.recast || cast.redesign.close)) {
                s.companionNextCast = now + 30;
                return "Recast " + cast.ability.name();
            }
            return "";
        }
        if (now < s.companionNextCast) return "";
        var creature = CreatureCombat.hud(player);
        if (!creature.isEmpty()) {
            for (int slot : new int[]{4, 5, 3, 0, 1, 2}) {
                if (slot >= creature.size() || creature.get(slot).state() != CombatPackets.State.READY
                        || slot == 3 && nearbyEnemies < 2 && target.getMaxHealth() < 80) continue;
                int input = slot >= 4 ? slot - 1 : slot == 3 ? 6 : slot;
                press(player, input);
                if (CreatureCombat.hud(player).get(slot).state() != CombatPackets.State.READY) {
                    s.companionNextCast = now + (slot == 3 ? 68 : 36);
                    return slot >= 4 && slot - 4 < s.equipment.size() ? SkillTreeDefinitions.passive(s.equipment.get(slot - 4))
                            .map(passive -> passive.title()).orElse("Creature tree skill")
                            : com.rabpitz.classskilltree.data.CreatureSkills.skillName(CreatureCombat.form(player), slot);
                }
            }
            return "";
        }
        for (int slot = 0; slot < s.equipment.size(); slot++) {
            String id = s.equipment.get(slot);
            var passive = SkillTreeDefinitions.passive(id).orElse(null);
            if (passive == null) continue;
            if (id.equals(SkillTreeDefinitions.SHIELD_RELAY)) {
                if (ally == null || !player.hasLineOfSight(ally) || player.distanceToSqr(ally) > 14 * 14
                        || ally.getHealth() >= ally.getMaxHealth() * .72F || SiegeClassSkills.cooldownTicks(player, id) > 0) continue;
                player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, ally.getEyePosition());
                press(player, slot + 3);
                if (SiegeClassSkills.cooldownTicks(player, id) > 0) { s.companionNextCast = now + 40; return passive.title(); }
                return "";
            }
            if (id.equals(SkillTreeDefinitions.RIFT_CONVERGENCE)) {
                if (nearbyEnemies >= 2 && distance < 18 * 18 && SiegeClassSkills.cooldownTicks(player, id) == 0) {
                    press(player, slot + 3);
                    if (SiegeClassSkills.cooldownTicks(player, id) > 0) { s.companionNextCast = now + 40; return passive.title(); }
                    return "";
                }
                continue;
            }
            if ((!CombatAbilityCatalog.armed(passive) && !id.equals("rogue_kill_contract_passive"))
                    || s.arms.containsKey(id) || treeReadyAt(player, id) > now || CombatTreeRules.remaining(player, id) > 0) continue;
            if (distance > 12 * 12 && !passive.path().equals("archer")) continue;
            press(player, slot + 3);
            s.companionNextCast = now + 32;
            return s.arms.containsKey(id) ? "Armed " + passive.title() : "";
        }
        int first = s.companionNextSlot;
        for (int slot : new int[]{2, first, 1 - first}) {
            if (slot >= s.kit.size() || s.casts[slot] != null || readyAt(player, s.specialization, slot, now) > now) continue;
            var ability = s.kit.get(slot);
            if (slot == 2 && nearbyEnemies < 2 && target.getMaxHealth() < 80) continue;
            if (ability.aim() == CombatAbilityCatalog.Aim.SELF && distance > 8 * 8) continue;
            if (ability.aim() == CombatAbilityCatalog.Aim.ALLY) {
                if (ally == null || ally.getHealth() >= ally.getMaxHealth() * .8F || !player.hasLineOfSight(ally)) continue;
                player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, ally.getEyePosition());
            }
            press(player, slot);
            if (s.casts[slot] != null) {
                if (slot < 2) s.companionNextSlot = 1 - slot;
                s.companionNextCast = now + (slot == 2 ? 74 : 44);
                return ability.name();
            }
        }
        return "";
    }

    public static void press(ServerPlayer player, int slot, int lateral) {
        if (!eligible(player)) return;
        Session s = session(player);
        long now = player.serverLevel().getGameTime();
        if (now < s.nextInput) return;
        s.nextInput = now + 3;
        refresh(player, s, now);
        if (CreatureCombat.input(player, slot)) { s.dirty = true; return; }
        if (slot >= 6) return;
        if (slot >= 3) {
            pressTree(player, s, slot - 3, now);
            return;
        }
        if (s.kit.isEmpty()) return;
        Cast prior = s.casts[slot];
        if (prior != null) {
            if (prior.redesign != null) RedesignCombat.recast(player, prior.redesign);
            else if (prior.ranger == null) recast(player, s, prior, now);
            return;
        }
        Ability ability = s.kit.get(slot);
        if (readyAt(player, s.specialization, slot, now) > now) return;
        ServerLevel level = player.serverLevel();
        int count = CAST_COUNTS.getOrDefault(level, 0);
        if (count >= ARENA_CAST_LIMIT) {
            player.displayClientMessage(Component.literal("Too many abilities active nearby. Try again shortly."), true);
            return;
        }
        int paid = SiegeSpecializations.paidLevels(player, slot + 1);
        var evolution = SkillEvolution.get(s.specialization, slot);
        boolean reworked = ability.program().startsWith("warrior_");
        WarriorRework.Cast custom = reworked ? WarriorRework.prepare(player, ability, paid) : null;
        if (reworked && custom == null) return;
        Vec3 point = custom == null ? point(player, ability, paid * evolution.reach()) : custom.point;
        if (point == null || !level.hasChunkAt(BlockPos.containing(point))) return;
        if (ability.program().equals("raise")) {
            point = CombatEchoes.gravePoint(player, point);
            if (point == null) {
                player.displayClientMessage(Component.literal("No fallen Recruit of yours near the aimed point."), true);
                return;
            }
        }
        if (ability.program().equals("orders") && !CombatEchoes.hasEchoes(player)) {
            player.displayClientMessage(Component.literal("Raise a Recruit echo before issuing an order."), true);
            return;
        }
        if (ability.program().equals("heaven") && (!canMove(player, player.position().add(0, 1, 0))
                || !canMove(player, player.position().add(0, 2, 0)))) {
            player.displayClientMessage(Component.literal("Heaven's Judgment needs two blocks of clear space above you."), true);
            return;
        }
        var cast = new Cast(++nextId, ability, slot, s.specialization, level, point, player.getYRot(), now, player.getId(),
                snapshotAbilityPower(player), paid);
        cast.affinity = SiegeSpecializations.elementalMageAffinity(player);
        if (!cast.affinity.isEmpty()) {
            cast.school = cast.affinity;
            if (!cast.specialization.equals("necromancer")) {
                cast.elementMesh = CombatChoreography.Motif.valueOf("MAGE_" + cast.affinity.toUpperCase(java.util.Locale.ROOT)
                        + (cast.specialization.equals("spellblade") ? "_BLADE_" : "_CASTER_") + (slot + 1));
            }
        }
        if (RangerDuelistAbilities.handles(ability)) {
            cast.ranger = RangerDuelistAbilities.prepare(player, ability, slot, paid, now);
            if (cast.ranger == null) return;
            cast.end = now + cast.ranger.duration;
        }
        if (RedesignCombat.handles(ability)) {
            cast.redesign = RedesignCombat.prepare(player, ability, slot, paid, now, Integer.signum(lateral));
            if (cast.redesign == null) {
                s.nextInput = now + 10;
                return;
            }
            cast.point = cast.redesign.point;
            cast.end = now + cast.redesign.duration;
        }
        cast.warrior = custom;
        if (GreatKnightAegis.PROGRAM.equals(ability.program())) cast.end = now + GreatKnightAegis.duration(paid);
        s.casts[slot] = cast;
        CAST_COUNTS.put(level, count + 1);
        // Reserve the full timer on disk before effects start so logout and crashes cannot refill it.
        setReadyAt(player, cast, cast.end + cast.cooldownTicks());
        if (!GreatKnightAegis.PROGRAM.equals(ability.program()))
            castSound(cast,point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.CAST);
        withCastAudio(cast, () -> {
            if (cast.redesign != null) RedesignCombat.start(player, cast.redesign);
            else if (cast.ranger != null) RangerDuelistAbilities.start(player, cast.ranger, now);
            else if (custom == null) start(player, cast);
            else {
                WarriorRework.start(player, custom, s.warrior);
                cast.threshold = custom.threshold();
            }
        });
        s.dirty = true;
        if(slot==2) announceUltimate(player,ability.name(),ability.color().rgb);
        else announceSkill(player,point,ability.name());
        sendCue(cast, now, 0);
        if (!GreatKnightAegis.PROGRAM.equals(ability.program())) playCueSound(cast, false);
        if (custom == null && cast.ranger == null && cast.redesign == null) signature(cast, false);
    }

    static void announceSkill(ServerPlayer caster,Vec3 point,String ability) {
        Component message=Component.literal(caster.getGameProfile().getName()+" activated "+ability).withStyle(ChatFormatting.GOLD);
        for(ServerPlayer viewer:caster.serverLevel().players()) {
            if(viewer==caster||viewer.distanceToSqr(point)<=VIEW_RANGE*VIEW_RANGE)viewer.sendSystemMessage(message);
        }
    }

    static void announceUltimate(ServerPlayer caster,String ability,int color) {
        var title=Component.literal(ability).withStyle(style->style.withColor(color).withBold(true));
        var name=Component.literal(caster.getGameProfile().getName()).withStyle(ChatFormatting.WHITE);
        var chat=Component.literal("[ULTIMATE] ").withStyle(ChatFormatting.GOLD,ChatFormatting.BOLD)
                .append(name.copy().withStyle(style->style.withBold(false)))
                .append(Component.literal(" unleashed ").withStyle(ChatFormatting.GRAY))
                .append(title.copy());
        for(ServerPlayer viewer:caster.server.getPlayerList().getPlayers()){
            viewer.sendSystemMessage(chat);
            viewer.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(3,25,10));
            viewer.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(name));
            viewer.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(title));
            viewer.playNotifySound(SoundEvents.BEACON_POWER_SELECT,SoundSource.MASTER,.56F,.79F);
        }
    }

    static void shakeVerdict(ServerPlayer caster,Vec3 point,int evolution) {
        var cue=new CombatPackets.Cue(++nextId,point,0,1.45F+evolution*.24F,
                CombatChoreography.Motif.CREATURE_VERDICT,CombatAbilityCatalog.Tone.GOLD,17,17,
                CombatPackets.VERDICT_SHAKE,Motion.BURST,0,0,evolution);
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(),cue);
    }

    static int hellgateSky(ServerLevel level,ServerPlayer actor,int id,Vec3 point,int ticks,int stage){
        var cue=rangerCue(actor,id,point,0,0,CombatChoreography.Motif.HELLGATE,CombatAbilityCatalog.Tone.RED,
                ticks,CombatPackets.HELLGATE_SKY,Motion.LINK,0,stage,0);
        for(var viewer:level.players())
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->viewer),cue);
        return cue.id();
    }

    static int auditSevenfold(net.minecraft.commands.CommandSourceStack source) {
        var level = source.getLevel();
        var profile = new com.mojang.authlib.GameProfile(
                UUID.fromString("192d29af-bf88-45bf-8242-06248b82a21a"), "SevenfoldAudit");
        var player = net.minecraftforge.common.util.FakePlayerFactory.get(level, profile);
        var zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        var skeleton = net.minecraft.world.entity.EntityType.SKELETON.create(level);
        var spider = net.minecraft.world.entity.EntityType.SPIDER.create(level);
        if (zombie == null || skeleton == null || spider == null) return 0;
        long now = level.getGameTime();
        var session = new Session(level);
        session.specialization = "holy_knight";
        Session previous = SESSIONS.put(player.getUUID(), session);
        try {
            if (!SiegeClassSkills.enemy(zombie) || !SiegeClassSkills.undead(zombie)
                    || !SiegeClassSkills.enemy(skeleton) || SiegeClassSkills.undead(spider))
                throw new IllegalStateException("hostile and undead filters");
            var ability = CombatAbilityCatalog.kit("holy_knight").get(0);
            for (int stage = 0; stage <= 3; stage++) {
                var cast = new Cast(1, ability, 0, session.specialization, level, player.position(), 0, now, player.getId(), 12, stage);
                session.casts[0] = cast;
                zombie.addTag("PVEDefender");
                damage(new LivingDamageEvent(zombie, player.damageSources().playerAttack(player), 10));
                zombie.removeTag("PVEDefender");
                damage(new LivingDamageEvent(spider, player.damageSources().playerAttack(player), 10));
                damage(new LivingDamageEvent(zombie, player.damageSources().magic(), 10));
                if (cast.reportedCount != 0) throw new IllegalStateException("invalid attack counted");
                for (int hit = 1; hit <= 8; hit++) {
                    LivingEntity target = hit % 2 == 0 ? skeleton : zombie;
                    var damageSource = player.damageSources().playerAttack(player);
                    if (hit == 3) {
                        // Exercise a confirmed direct hit with a non-vanilla player damage type.
                        recordMeleeAttempt(new AttackEntityEvent(player, target));
                        damageSource = player.damageSources().mobAttack(player);
                    }
                    var event = new LivingDamageEvent(target, damageSource, 10);
                    damage(event);
                    float expected = hit == 7 ? 11.5F * SkillEvolution.sevenfoldPercent(stage) / 100F : 11.5F;
                    if (cast.reportedCount != hit % 7 || Math.abs(event.getAmount() - expected) > .001F)
                        throw new IllegalStateException("level " + (stage + 1) + ", hit " + hit);
                }
            }
            session.specialization = "spellblade";
            var spellblade = CombatAbilityCatalog.kit("spellblade").get(0);
            for (String affinity : List.of("fire", "ice", "lightning", "nature", "blood", "holy",
                    "ender", "evocation", "aqua", "abyssal", "eldritch", "technomancy")) {
                for (int stage = 0; stage <= 3; stage++) {
                    var infusion = new Cast(2, spellblade, 0, "spellblade", level, player.position(), 0,
                            now, player.getId(), 12, stage);
                    infusion.affinity = affinity;
                    infusion.school = affinity;
                    session.casts[0] = infusion;
                    session.warriorFollowups.clear();
                    var melee = new LivingDamageEvent(zombie, player.damageSources().playerAttack(player), 10);
                    damage(melee);
                    if (Math.abs(melee.getAmount() - (12.5F + stage)) > .001F
                            || session.warriorFollowups.size() != 1 || !infusion.school.equals(affinity))
                        throw new IllegalStateException("Mage infusion damage or reaction mismatch: " + affinity + "/" + stage);
                    var magic = new LivingDamageEvent(zombie, player.damageSources().indirectMagic(player, player), 10);
                    damage(magic);
                    if (magic.getAmount() != 10 || session.warriorFollowups.size() != 1)
                        throw new IllegalStateException("Mage infusion applied to generated magic: " + affinity);
                }
            }
            source.sendSuccess(() -> Component.literal("Mage infusion audit passed: 12 affinities, four levels, direct melee only."), false);
            source.sendSuccess(() -> Component.literal("Sevenfold audit passed: 4 levels, 32 hit events."), false);
            return 1;
        } catch (IllegalStateException failure) {
            source.sendFailure(Component.literal("Sevenfold audit failed: " + failure.getMessage()));
            return 0;
        } finally {
            if (previous == null) SESSIONS.remove(player.getUUID()); else SESSIONS.put(player.getUUID(), previous);
        }
    }

    static int status(ServerPlayer player) {
        Session s = session(player);
        long now = player.serverLevel().getGameTime();
        refresh(player, s, now);
        if (s.kit.isEmpty()) {
            player.displayClientMessage(Component.literal("Choose a specialization at Rank B."), true);
            return 0;
        }
        StringBuilder status = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) status.append("  |  ");
            Ability ability = s.kit.get(i);
            Cast current = s.casts[i];
            long ticks = (current == null ? readyAt(player, s.specialization, i, now) : current.end) - now;
            status.append(ability.name()).append(' ');
            if (ticks <= 0) status.append("Ready");
            else status.append(current == null ? "CD " : "Active ").append((ticks + 19) / 20).append('s');
        }
        player.displayClientMessage(Component.literal(status.toString()), true);
        return 1;
    }

    private static void pressTree(ServerPlayer player, Session s, int slot, long now) {
        if (slot >= s.equipment.size()) return;
        String id = s.equipment.get(slot);
        if (SkillTreeDefinitions.SHIELD_RELAY.equals(id) || SkillTreeDefinitions.RIFT_CONVERGENCE.equals(id)) {
            if (SiegeClassSkills.cast(player) > 0) s.dirty = true;
            return;
        }
        var passive = SkillTreeDefinitions.passive(id).orElse(null);
        if (!CombatAbilityCatalog.armed(passive) && !id.equals("rogue_kill_contract_passive")) return;
        if (s.arms.containsKey(id) || treeReadyAt(player, id) > now || CombatTreeRules.remaining(player, id) > 0) return;
        int duration = id.equals("rogue_kill_contract_passive") ? 20 * 120 : 20 * 30;
        s.arms.put(id, new Arm(now + duration, duration));
        clearCounters(player, id);
        s.dirty = true;
        if (id.equals("rogue_kill_contract_passive")) SkillTreeEvents.requestKillContract(player);
    }

    private static void clearCounters(ServerPlayer player, String id) {
        switch (id) {
            case "rogue_thorned_rose_passive" -> player.getPersistentData().remove("CSTThornedRoseHits");
            case "mage_phoenix_master_passive" -> player.getPersistentData().remove("CSTPhoenixFireCasts");
            default -> CombatTreeRules.clearCounter(player, id);
        }
    }

    static void treeProgress(ServerPlayer player, String id, int count, int threshold) {
        Session s = SESSIONS.get(player.getUUID());
        if (s == null) return;
        Arm arm = s.arms.get(id);
        if (arm == null || arm.activeUntil != 0) return;
        arm.count = count;
        arm.threshold = threshold;
        s.dirty = true;
    }

    static boolean treeTriggered(ServerPlayer player, String id, int duration, int cooldown) {
        Session s = SESSIONS.get(player.getUUID());
        if (s == null) return false;
        Arm arm = s.arms.get(id);
        if (arm == null || arm.activeUntil > 0) return false;
        long now = player.serverLevel().getGameTime();
        arm.activeDuration = Math.max(1, duration);
        arm.activeUntil = now + arm.activeDuration;
        arm.cooldown = cooldown;
        cooldowns(player, true).putLong(id, arm.activeUntil + cooldown);
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, .54F, 1.36F);
        s.dirty = true;
        return true;
    }

    static void refreshTriggeredTreeSkill(ServerPlayer player, String id) {
        Session session = SESSIONS.get(player.getUUID());
        Arm arm = session == null ? null : session.arms.get(id);
        if (arm == null || arm.activeUntil == 0) return;
        long activeUntil = player.serverLevel().getGameTime() + arm.activeDuration;
        if (activeUntil <= arm.activeUntil) return;
        arm.activeUntil = activeUntil;
        long readyAt = activeUntil + arm.cooldown;
        cooldowns(player, true).putLong(id, readyAt);
        CombatTreeRules.setNativeEnd(player, id, readyAt);
        session.dirty = true;
    }

    static void treeEnded(ServerPlayer player, String id) {
        Session s = SESSIONS.get(player.getUUID());
        Arm arm = s == null ? null : s.arms.remove(id);
        if (arm == null || arm.activeUntil == 0) return;
        long now = player.serverLevel().getGameTime();
        cooldowns(player, true).putLong(id, now + arm.cooldown);
        CombatTreeRules.setNativeEnd(player, id, now + arm.cooldown);
        s.dirty = true;
    }

    static void onTreeFeedback(ServerPlayer player, String message) {
        Session s = SESSIONS.get(player.getUUID());
        if (s == null || s.arms.isEmpty()) return;
        for (var entry : s.arms.entrySet()) {
            if (entry.getValue().activeUntil != 0 || CombatTreeRules.hasNativeCooldown(entry.getKey())) continue;
            if (entry.getKey().equals("warrior_wardens_revenge_passive") && !message.contains("+300%")) continue;
            var p = SkillTreeDefinitions.PASSIVES.get(entry.getKey());
            if (p != null && message.startsWith(p.title())) treeTriggered(player, entry.getKey(), 20, 240);
        }
    }

    static void beginFireCast(ServerPlayer player) {
        Session s = SESSIONS.get(player.getUUID());
        Arm arm = s == null ? null : s.arms.get("mage_phoenix_master_passive");
        if (arm != null && arm.activeUntil == 0) arm.firePending = true;
    }

    static void directTreeCast(ServerPlayer player, String id, int duration, int cooldown) {
        Session s = session(player);
        long now = player.serverLevel().getGameTime();
        s.arms.put(id, new Arm(now + duration, duration));
        treeTriggered(player, id, duration, cooldown);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Session s = session(player);
        long now = player.serverLevel().getGameTime();
        if (s.level != player.serverLevel() || !eligible(player)) {
            RangerDuelistAbilities.cancelFlights(player);
            if (s.level != player.serverLevel()) s.dirty = true;
            clear(player, s, now);
            s.level = player.serverLevel();
        }
        if (s.lastRefresh == Long.MIN_VALUE || player.tickCount % 40 == 0) refresh(player, s, now);
        if (!s.warriorFollowups.isEmpty()) {
            for (Runnable followup : s.warriorFollowups) followup.run();
            s.warriorFollowups.clear();
        }
        RangerDuelistAbilities.tickFlights(player);
        RedesignCombat.tickPassives(player);
        if (!s.specialization.isEmpty()) WarriorRework.passiveTick(player, s.specialization, s.warrior, now);
        for (int i = 0; i < 3; i++) {
            Cast cast = s.casts[i];
            if (cast != null && !tickCast(player, s, cast, now)) finish(player, s, cast, now);
        }
        tickHolySlashes(player, s, now);
        for (int slot = 0; slot < s.evolutionPulses.length; slot++) {
            var pulse = s.evolutionPulses[slot];
            if (pulse != null && now >= pulse.due()) {
                s.evolutionPulses[slot] = null;
                EvolutionEffects.release(player, pulse);
            }
        }
        if (!s.arms.isEmpty()) {
            var it = s.arms.entrySet().iterator();
            while (it.hasNext()) {
                var entry = it.next();
                Arm arm = entry.getValue();
                if (entry.getKey().equals("rogue_kill_contract_passive") && arm.activeUntil == 0
                        && player.getPersistentData().hasUUID("CSTKillContractTarget")) {
                    arm.activeUntil = arm.expires;
                    arm.activeDuration = arm.duration;
                    s.dirty = true;
                }
                boolean contractComplete = entry.getKey().equals("rogue_kill_contract_passive") && arm.activeUntil > 0
                        && !player.getPersistentData().hasUUID("CSTKillContractTarget");
                if (contractComplete || now >= (arm.activeUntil == 0 ? arm.expires : arm.activeUntil)) {
                    if (arm.activeUntil == 0) cooldowns(player, true).putLong(entry.getKey(), now + 40);
                    if (entry.getKey().equals("rogue_kill_contract_passive"))
                        SkillTreeEvents.cancelCombatContract(player);
                    clearCounters(player, entry.getKey());
                    it.remove();
                    s.dirty = true;
                }
            }
        }
        if (s.dirty || s.hudCheck != 0 && now >= s.hudCheck) syncHud(player, s, now);
    }

    private static boolean tickCast(ServerPlayer player, Session s, Cast c, long now) {
        Cast previous=SOUND_CAST.get();
        SOUND_CAST.set(c);
        try {
            return runCastTick(player,s,c,now);
        } finally {
            restoreCastAudio(previous);
        }
    }

    private static boolean runCastTick(ServerPlayer player, Session s, Cast c, long now) {
        int elapsed = (int) (now - c.start);
        if (c.warrior != null) {
            boolean keep = WarriorRework.tick(player, c.warrior, s.warrior, elapsed, c.durationTicks());
            c.point = c.warrior.point;
            if (!keep && c.warrior.program.equals("warrior_dread_end") && elapsed>=c.durationTicks())
                perform(player,c,"slam",4);
            if (keep && elapsed > 0 && elapsed % 20 == 0 && !GreatKnightAegis.PROGRAM.equals(c.warrior.program))
                sendCue(c, now, c.nextBeat, true);
            int progress = c.warrior.progress();
            if (progress != c.reportedCount) {
                c.reportedCount = progress;
                s.dirty = true;
            }
            return keep;
        }
        if (c.redesign != null) {
            boolean keep = RedesignCombat.tick(player, c.redesign, elapsed);
            c.point = c.redesign.point;
            if (keep && elapsed > 0 && elapsed % 20 == 0) sendCue(c, now, 0, true);
            return keep;
        }
        if (c.ranger != null) {
            boolean keep = RangerDuelistAbilities.tick(player, c.ranger, elapsed);
            if (c.ranger.program.equals("ranger_horizon")) {
                c.threshold = 2;
                if (c.reportedCount != c.ranger.pips) {
                    c.reportedCount = c.ranger.pips;
                    s.dirty = true;
                }
            } else if (c.ranger.program.equals("ranger_far")) {
                c.threshold = 2;
                int armed = c.ranger.shots & 1;
                if (c.reportedCount != armed) {
                    c.reportedCount = armed;
                    s.dirty = true;
                }
            }
            if (keep && elapsed % 20 == 0) sendCue(c, now, 0, true);
            return keep;
        }
        var beats = c.ability.beats();
        while (c.nextBeat < beats.size() && beats.get(c.nextBeat).tick() <= elapsed) {
            var beat = beats.get(c.nextBeat++);
            perform(player, c, beat.action(), c.nextBeat);
            if (now < c.end) sendCue(c, now, c.nextBeat);
        }
        if (c.ability.beats().isEmpty()) customTick(player, s, c, elapsed);
        if (now >= c.end) {
            if (c.storm != null && c.storm.hasPending()) return true;
            if (c.paid >= 2 && canEvolveFinale(player, c)) {
                Vec3 point = c.ability.aim() == CombatAbilityCatalog.Aim.SELF ? player.position() : c.point;
                var pulse = new EvolutionEffects.Pending(c.evolution.style(), c.level, point, c.yaw, radius(c),
                        power(c, c.paid == 2 ? .38F : .55F), c.ability.color(), c.paid, now + 12);
                s.evolutionPulses[c.slot] = pulse;
                EvolutionEffects.preview(pulse);
            }
            return false;
        }
        // New viewers receive the current phase without a per-tick range scan.
        if (elapsed > 0 && elapsed % 20 == 0) sendCue(c, now, c.nextBeat, true);
        return true;
    }

    private static boolean canEvolveFinale(ServerPlayer player, Cast cast) {
        return switch (cast.ability.program()) {
            case "holy_fire", "heaven", "benediction", "last_toll", "raise", "march", "orders" -> false;
            case "one_breath" -> cast.recast && cast.counts != null && !cast.counts.isEmpty();
            case "riposte" -> cast.power > 0;
            case "sword_guard", "hunger", "charge_fire", "charge_kiln", "charge_ice", "brambles", "ledger",
                    "weave", "forge", "blades", "volley", "nodes", "prism", "portal", "rail" -> cast.power > 0;
            default -> true;
        };
    }

    private static void refresh(ServerPlayer player, Session s, long now) {
        s.lastRefresh = now;
        List<String> equipment = SkillTreeServer.equippedPassives(player);
        equipmentChanged(player, equipment);
        String id = SiegeSpecializations.rank(player) > 0 ? SiegeSpecializations.specialization(player) : "";
        if (s.specialization.equals(id)) return;
        clear(player, s, now);
        RangerDuelistAbilities.specializationChanged(player, s.specialization, id);
        s.specialization = id;
        s.kit = CombatAbilityCatalog.kit(id);
        if (id.equals("holy_knight")) migrateBenedictionTimer(player, now);
        s.momentum = 0;
        s.prepared.clear();
        s.dirty = true;
    }

    private static void migrateBenedictionTimer(ServerPlayer player, long now) {
        CompoundTag timers = cooldowns(player, true);
        String flag = "Benediction120";
        if (timers.getBoolean(flag)) return;
        String ultimate = "holy_knight2";
        if (timers.getLong(ultimate) > now)
            timers.putLong(ultimate, Math.max(now, timers.getLong(ultimate) - 120 * 20L));
        timers.putBoolean(flag, true);
    }

    private static void syncHud(ServerPlayer player, Session s, long now) {
        s.dirty = false;
        s.hudCheck = 0;
        var creature = CreatureCombat.hud(player);
        if (!creature.isEmpty()) {
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CombatPackets.Hud(creature, -1, false, true));
            return;
        }
        var slots = buildHudSlots(player, s, now);
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CombatPackets.Hud(List.of(slots), s.specialization.equals("soul_duelist") ? RangerDuelistAbilities.souls(player) : -1,
                rangerActive(player, 1, "ranger_echo") != null));
    }

    private static Slot[] buildHudSlots(ServerPlayer player, Session s, long now) {
        Slot[] slots = START_SLOTS.clone();
        for (int i = 0; i < s.kit.size(); i++) {
            Ability a = s.kit.get(i);
            Cast current = s.casts[i];
            long finish = readyAt(player, s.specialization, i, now);
            if (finish > now && (s.hudCheck == 0 || finish < s.hudCheck)) s.hudCheck = finish;
            slots[i] = current != null
                    ? new Slot(abilityIcon(a), State.ACTIVE, (int) (current.end - now), current.durationTicks(), current.reportedCount, current.threshold, a.color().rgb)
                    : new Slot(abilityIcon(a), finish > now ? State.COOLDOWN : State.READY, (int) Math.max(0, finish - now), cooldownTicks(a, SiegeSpecializations.paidLevels(player, i + 1)), 0, 0, a.color().rgb);
        }
        for (int i = 0; i < s.equipment.size(); i++) {
            String id = s.equipment.get(i);
            var p = SkillTreeDefinitions.passive(id).orElse(null);
            if (p == null) continue;
            boolean direct = SkillTreeDefinitions.SHIELD_RELAY.equals(id) || SkillTreeDefinitions.RIFT_CONVERGENCE.equals(id)
                    || id.equals("rogue_kill_contract_passive");
            Arm arm = s.arms.get(id);
            if (arm != null) {
                boolean active = arm.activeUntil > 0;
                slots[i + 3] = new Slot(p.icon(), active ? State.ACTIVE : State.ARMED,
                        (int) Math.max(0, (active ? arm.activeUntil : arm.expires) - now), active ? arm.activeDuration : arm.duration,
                        arm.count, arm.threshold, 0x8DD3F4);
                continue;
            }
            boolean armed = CombatAbilityCatalog.armed(p);
            int remaining = 0;
            if (direct || armed) {
                remaining = (int) Math.max(CombatTreeRules.remaining(player, id), treeReadyAt(player, id) - now);
                if (remaining > 0 && (s.hudCheck == 0 || now + remaining < s.hudCheck)) s.hudCheck = now + remaining;
            }
            State state = remaining > 0 ? State.COOLDOWN : direct || armed ? State.READY : State.PASSIVE;
            slots[i + 3] = new Slot(p.icon(), state, remaining, remaining, 0, 0, 0x8DD3F4);
        }
        return slots;
    }

    private static String abilityIcon(Ability ability) {
        if (GreatKnightAegis.PROGRAM.equals(ability.program())) return "minecraft:shield";
        return switch (ability.shape()) {
            case RING, SEAL, HALO -> "minecraft:amethyst_shard";
            case CROWN -> "minecraft:golden_helmet";
            case BLADES, CRESCENT -> "minecraft:diamond_sword";
            case CROSS -> "minecraft:iron_axe";
            case FISSURE -> "minecraft:magma_block";
            case GATE -> "minecraft:stone_bricks";
            case GRID -> "minecraft:repeater";
            case PYLONS -> "minecraft:end_rod";
            case RAIL -> "minecraft:crossbow";
            case WAVES -> "minecraft:prismarine_shard";
            case WINGS -> "minecraft:feather";
            case PETAL -> "minecraft:pink_petals";
        };
    }

    private static void recast(ServerPlayer player, Session s, Cast c, long now) {
        if (c.warrior != null) {
            Vec3 before=c.warrior.point;
            boolean redirected=c.warrior.redirected, fired=c.warrior.fired, complete=c.warrior.complete;
            withCastAudio(c,()->WarriorRework.recast(player,c.warrior));
            if (redirected!=c.warrior.redirected || fired!=c.warrior.fired || complete!=c.warrior.complete
                    || !before.equals(c.warrior.point)) {
                c.point=c.warrior.point;
                castSound(c,c.point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.RELEASE);
                poseBeat(c,c.point,67);
            }
            return;
        }
        if (c.recast || now <= c.start + 4 || now >= c.end) return;
        switch (c.ability.program()) {
            case "fissures" -> {
                c.recastYaw = player.getYRot();
                c.recast = true;
                return;
            }
            case "clockwork", "petals" -> { return; }
            case "one_breath" -> {
                if (c.targets().isEmpty()) return;
                c.threshold = 0;
                s.dirty = true;
            }
            case "exit_wound" -> {
                if (c.origin != null) move(player, c.origin);
            }
            case "orders" -> {
                Vec3 point = point(player, c.ability, c.paid * c.evolution.reach());
                if (point == null || !c.level.hasChunkAt(BlockPos.containing(point))) return;
                c.point = point;
                CombatEchoes.order(player, point, c.end);
            }
            case "bounty", "dividend", "holy_fire", "heaven", "benediction", "grave", "black_mass", "last_toll", "knight_crown", "sword_guard" -> { return; }
            case "raise", "march" -> { return; }
            default -> {
                c.yaw = player.getYRot();
                if (c.ability.aim() != CombatAbilityCatalog.Aim.SELF && c.ability.aim() != CombatAbilityCatalog.Aim.ALLY) {
                    Vec3 point = point(player, c.ability, c.paid * c.evolution.reach());
                    if (point != null && point.distanceToSqr(c.point) <= 64 && c.level.hasChunkAt(BlockPos.containing(point)))
                        c.point = point;
                }
            }
        }
        c.recast = true;
        castSound(c,c.point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.RELEASE);
        sendCue(c, now, 1);
    }

    private static void sendCue(Cast c, long now, int spark) {
        sendCue(c, now, spark, false);
    }

    private static void sendCue(Cast c, long now, int spark, boolean newcomersOnly) {
        if (GreatKnightAegis.PROGRAM.equals(c.ability.program()) || GreatKnightCombo.PROGRAM.equals(c.ability.program())) return;
        if (c.ability.program().equals("ranger_far")) return;
        int follow = c.ability.aim() == CombatAbilityCatalog.Aim.SELF && !c.ability.program().equals("heaven")
                ? c.casterId : 0;
        var motif = c.storm == null ? c.visual.motif() : CombatChoreography.Motif.RAVEN_WINGS;
        if (c.elementMesh != null) motif = c.elementMesh;
        if ((c.ability.program().equals("warrior_silk_volley") || c.ability.program().equals("warrior_hunt")) && c.warrior != null
                && c.level.getEntity(c.warrior.target) instanceof LivingEntity target) follow = target.getId();
        var packet = new CombatPackets.Cue(c.id, c.point, c.yaw, radius(c), motif, c.tone(),
                (int) Math.max(0, c.end - now), c.durationTicks(), spark, Motion.FORM, follow, c.visual.id(), c.paid, c.casterId, 0,
                c.redesign != null ? c.redesign.tier : c.ranger == null ? -1 : c.ranger.tier);
        if (newcomersOnly && c.viewers != null) c.viewers.removeIf(id -> {
            ServerPlayer viewer = c.level.getServer().getPlayerList().getPlayer(id);
            return viewer == null || viewer.serverLevel() != c.level;
        });
        for (ServerPlayer viewer : c.level.players()) {
            boolean nearby = viewer.distanceToSqr(c.point) <= VIEW_RANGE * VIEW_RANGE;
            boolean known = c.viewers != null && c.viewers.contains(viewer.getUUID());
            if (newcomersOnly && known || !nearby && (!known || now < c.end)) continue;
            if (nearby && now < c.end) {
                if (c.viewers == null) c.viewers = new HashSet<>();
                c.viewers.add(viewer.getUUID());
            }
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), packet);
        }
    }

    private static void showMotion(Cast cast, Motion motion, int ticks) {
        long now = cast.level.getGameTime();
        if (cast.lastMotion == now) return;
        cast.lastMotion = now;
        boolean finale = now >= cast.end;
        boolean heaven = cast.ability.program().equals("heaven");
        boolean scriptedBeat = cast.ability.program().contains(":") && motion != Motion.WAVE;
        Motion animation = finale ? cast.visual.finale()
                : scriptedBeat || heaven && (motion == Motion.ASCEND || motion == Motion.FALL) ? motion : cast.visual.impact();
        int phase = cast.visualBeat++ & 31;
        float yaw = cast.yaw;
        if (cast.visual.motif() == CombatChoreography.Motif.STANDARDS && !finale)
            yaw += (phase % 3 - 1) * 26F;
        if (finale) ticks = Math.max(22, ticks);
        var motif = cast.visual.motif() == CombatChoreography.Motif.BLOOD_MOON
                ? cast.visual.accent() : cast.visual.motif();
        if (motif == CombatChoreography.Motif.SILK_VOLLEY) return;
        var packet = new CombatPackets.Cue(++nextId, cast.point, yaw, radius(cast), motif,
                cast.tone(), ticks, ticks, phase, animation, 0, cast.visual.id(), cast.paid,cast.casterId);
        sendLocalCue(cast.level, packet);
        if (!finale) castSound(cast,cast.point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.RELEASE);
        if (cast.warrior == null) signature(cast, finale);
    }

    private static void signature(Cast cast, boolean finale) {
        long now = cast.level.getGameTime();
        if (!finale && cast.lastAccent != Long.MIN_VALUE && now - cast.lastAccent < 18) return;
        if (cast.lastAccent == now) return;
        cast.lastAccent = now;
        int length = (finale ? 26 : 18) + cast.paid * 3;
        var profile = cast.visual;
        var point = cast.point;
        var packet = new CombatPackets.Cue(++nextId, point, cast.yaw + (cast.visualBeat % 2 == 0 ? -12 : 12),
                radius(cast) * (finale ? 1.03F : .78F), profile.accent(), cast.ability.color(),
                length, length, cast.visualBeat & 31, Motion.SIGNATURE, 0, profile.id(), cast.paid);
        sendLocalCue(cast.level, packet);
        cast.level.playSound(null, BlockPos.containing(point), signatureSound(profile.audio()), SoundSource.PLAYERS,
                finale ? .85F : .52F, finale ? .78F : 1.12F + .04F * cast.paid);
    }

    private static net.minecraft.sounds.SoundEvent signatureSound(CombatChoreography.Audio audio) {
        return switch (audio) {
            case BELL -> SoundEvents.BELL_RESONATE;
            case THUNDER -> SoundEvents.TRIDENT_THUNDER;
            case CHOIR -> SoundEvents.BEACON_ACTIVATE;
            case WRAITH -> SoundEvents.WITHER_SHOOT;
            case CHAIN -> SoundEvents.CHAIN_HIT;
            case ANVIL -> SoundEvents.ANVIL_LAND;
            case QUARRY -> SoundEvents.DEEPSLATE_BREAK;
            case BLADE -> SoundEvents.TRIDENT_THROW;
            case GLASS -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case MARCH -> SoundEvents.IRON_GOLEM_STEP;
            case CANNON -> SoundEvents.GENERIC_EXPLODE;
            case BONE -> SoundEvents.SKELETON_HURT;
            case PACK -> SoundEvents.WOLF_HOWL;
            case DRAKE -> SoundEvents.ENDER_DRAGON_GROWL;
            case POWDER -> SoundEvents.FIREWORK_ROCKET_BLAST;
            case GEAR -> SoundEvents.PISTON_CONTRACT;
            case BOW -> SoundEvents.CROSSBOW_SHOOT;
            case SPARK -> SoundEvents.EVOKER_CAST_SPELL;
            case AIR -> SoundEvents.PHANTOM_FLAP;
            case WOOD -> SoundEvents.ROOTED_DIRT_BREAK;
            case FIRE -> SoundEvents.BLAZE_SHOOT;
            case WATER -> SoundEvents.GENERIC_SPLASH;
            case VOID -> SoundEvents.ENDERMAN_TELEPORT;
        };
    }

    static int preview(ServerPlayer player, String id) {
        var abilities = CombatAbilityCatalog.kit(id);
        if (abilities.isEmpty()) {
            player.sendSystemMessage(Component.literal("Unknown specialization: " + id));
            return 0;
        }
        Vec3 center = player.position().add(forward(player.getYRot()).scale(9));
        Vec3 across = forward(player.getYRot() + 90);
        for (int i = 0; i < abilities.size(); i++) {
            var profile = CombatChoreography.profile(id, i);
            var tone = abilities.get(i).color();
            Vec3 point = center.add(across.scale((i - 1) * 5.3));
            previewCue(player, point, profile, tone, profile.motif(), Motion.FORM);
            previewCue(player, point, profile, tone, profile.accent(), Motion.SIGNATURE);
            final var sound = signatureSound(profile.audio());
            player.serverLevel().playSound(null, BlockPos.containing(point), sound, SoundSource.PLAYERS, .62F, 1F);
        }
        player.sendSystemMessage(Component.literal("Visual preview: " + abilities.stream()
                .map(Ability::name).collect(java.util.stream.Collectors.joining(" / "))));
        return 1;
    }

    private static void previewCue(ServerPlayer player, Vec3 point, CombatChoreography.Profile profile,
                                   CombatAbilityCatalog.Tone tone, CombatChoreography.Motif motif, Motion motion) {
        var packet = new CombatPackets.Cue(++nextId, point, player.getYRot(), 3.9F, motif,
                tone, 96, 96, 0, motion, 0, profile.id(), 2);
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    static void evolutionCue(ServerLevel level, Vec3 point, float yaw, float radius, CombatChoreography.Motif motif,
                             CombatAbilityCatalog.Tone tone, int ticks, Motion motion, int stage) {
        evolutionCue(level, point, yaw, radius, motif, tone, ticks, motion, stage, 0);
    }

    static void evolutionCue(ServerLevel level, Vec3 point, float yaw, float radius, CombatChoreography.Motif motif,
                             CombatAbilityCatalog.Tone tone, int ticks, Motion motion, int stage, int actor) {
        sendLocalCue(level, new CombatPackets.Cue(++nextId, point, yaw, radius, motif, tone,
                ticks, ticks, 0, motion, actor, 0, stage));
    }

    static void anchoredEvolutionCue(ServerLevel level, Vec3 point, float yaw, float radius,
                                     CombatChoreography.Motif motif, CombatAbilityCatalog.Tone tone,
                                     int ticks, Motion motion, int stage, int actor) {
        anchoredEvolutionCue(level, point, yaw, radius, motif, tone, ticks, motion, stage, actor, 0);
    }

    private static void anchoredEvolutionCue(ServerLevel level, Vec3 point, float yaw, float radius,
                                             CombatChoreography.Motif motif, CombatAbilityCatalog.Tone tone,
                                             int ticks, Motion motion, int stage, int actor, int profile) {
        sendLocalCue(level, new CombatPackets.Cue(++nextId, point, yaw, radius, motif, tone,
                ticks, ticks, 0, motion, 0, profile, stage, actor));
    }

    static int moonlightCue(ServerLevel level, int id, Vec3 point, float yaw,float radius, int ticks, int upgrade, int actor) {
        int cueId = id == 0 ? ++nextId : id;
        sendLocalCue(level, new CombatPackets.Cue(cueId, point, yaw, radius, CombatChoreography.Motif.LUNAR_MOON,
                CombatAbilityCatalog.Tone.SILVER, ticks, Math.max(1, ticks), 0, Motion.FORM, actor, 0, upgrade));
        return cueId;
    }

    static boolean deathStormActive(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        Cast cast = session == null ? null : session.casts[2];
        return cast != null && cast.storm != null && player.serverLevel() == cast.level
                && cast.level.getGameTime() < cast.end;
    }

    static void deathMarkCue(ServerLevel level, Vec3 point, int targetId) {
        sendLocalCue(level, new CombatPackets.Cue(++nextId, point, 0, 3.0F,
                CombatChoreography.Motif.BELLS, CombatAbilityCatalog.Tone.VIOLET,
                20, 20, 0, Motion.COLLAPSE, targetId));
    }

    private static void sendLocalCue(ServerLevel level, CombatPackets.Cue packet) {
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(packet.point()) <= VIEW_RANGE * VIEW_RANGE)
                SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), packet);
        }
    }

    static CombatPackets.Cue persistentVisual(ServerLevel level, Vec3 point, float yaw, float radius,
                                              CombatChoreography.Motif motif, CombatAbilityCatalog.Tone tone,
                                              int ticks, Motion motion, int evolution) {
        var packet=new CombatPackets.Cue(++nextId,point,yaw,radius,motif,tone,ticks,ticks,0,motion,0,0,evolution);
        sendLocalCue(level,packet);
        return packet;
    }

    static void clearPersistentVisual(ServerLevel level, CombatPackets.Cue old) {
        sendLocalCue(level,new CombatPackets.Cue(old.id(),old.point(),old.yaw(),old.radius(),old.motif(),old.tone(),
                0,old.total(),0,old.motion(),0,0,old.evolution()));
    }

    private static void finish(ServerPlayer player, Session s, Cast cast, long now) {
        if (cast.warrior != null) WarriorRework.finish(player, cast.warrior, cast.level);
        if (cast.redesign != null) RedesignCombat.finish(player, cast.redesign);
        if (cast.ranger != null) RangerDuelistAbilities.finish(player, cast.ranger, now);
        if (now >= cast.end && cast.ranger == null && cast.redesign == null) {
            showMotion(cast, Motion.BURST, 15);
            playCueSound(cast, true);
        }
        if (cast.ability.program().equals("heaven")) {
            if (now < cast.end && cast.origin != null && player.isAlive() && player.serverLevel() == cast.level)
                move(player, cast.origin);
        }
        s.casts[cast.slot] = null;
        CAST_COUNTS.computeIfPresent(cast.level, (level, count) -> count <= 1 ? null : count - 1);
        setReadyAt(player, cast, Math.min(now, cast.end) + cast.cooldownTicks());
        if (now>=cast.end || cast.connected) castSound(cast,cast.point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.TAIL);
        else castSound(cast,cast.point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.MISS);
        sendCue(cast, Math.max(now, cast.end), now>=cast.end?64:65);
        CombatEchoes.finish(cast.id, cast.level);
        s.dirty = true;
    }

    private static void clear(ServerPlayer player, Session s, long now) {
        for (Cast c : s.casts) if (c != null) finish(player, s, c, now);
        WarriorRework.clear(player, s.warrior);
        RedesignCombat.clear(player);
        s.warriorFollowups.clear();
        if (s.holySlashes != null) s.holySlashes.clear();
        java.util.Arrays.fill(s.evolutionPulses, null);
        if (!s.arms.isEmpty()) {
            s.arms.clear();
            SkillTreeEvents.cancelCombatContract(player);
            s.dirty = true;
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Session s = SESSIONS.remove(player.getUUID());
        if (s != null) clear(player, s, player.serverLevel().getGameTime());
        RangerDuelistAbilities.cancelFlights(player);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original && event.getEntity() instanceof ServerPlayer replacement) {
            RangerDuelistAbilities.cancelFlights(original);
            Session s = SESSIONS.remove(original.getUUID());
            if (s != null) clear(original, s, original.serverLevel().getGameTime());
            CompoundTag old = original.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            CompoundTag next = replacement.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            if (old.contains(SAVE)) {
                next.put(SAVE, old.getCompound(SAVE).copy());
                replacement.getPersistentData().put(Player.PERSISTED_NBT_TAG, next);
            }
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        SESSIONS.clear();
        CAST_COUNTS.clear();
        RangerDuelistAbilities.clearFlights();
        RedesignCombat.clearAll();
        nextId = 0;
    }

    private static Session session(ServerPlayer player) {
        return SESSIONS.computeIfAbsent(player.getUUID(), id -> new Session(player.serverLevel()));
    }

    private static boolean eligible(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !SiegeClassSkills.attackerTeam(p);
    }

    private static CompoundTag cooldowns(ServerPlayer p, boolean create) {
        CompoundTag root = p.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag cds = persisted.getCompound(SAVE);
        if (create && !persisted.contains(SAVE)) {
            persisted.put(SAVE, cds);
            root.put(Player.PERSISTED_NBT_TAG, persisted);
        }
        return cds;
    }

    private static long readyAt(ServerPlayer p, String id, int slot, long now) {
        CompoundTag saved = cooldowns(p, false);
        if (!saved.isEmpty() && !saved.getBoolean(BALANCED_COOLDOWNS)) {
            // Existing specialization timers used the old cooldown table. Leave equipment timers alone.
            for (String key : saved.getAllKeys()) {
                if (key.isEmpty()) continue;
                int index = key.length() - 1;
                int abilitySlot = key.charAt(index) - '0';
                if (abilitySlot < 0 || abilitySlot > 2) continue;
                List<Ability> kit = CombatAbilityCatalog.kit(key.substring(0, index));
                if (kit.isEmpty()) continue;
                long cap = now + cooldownTicks(kit.get(abilitySlot), 0);
                if (saved.getLong(key) > cap) saved.putLong(key, cap);
            }
            saved.putBoolean(BALANCED_COOLDOWNS, true);
        }
        return saved.getLong(id + slot);
    }

    static RangerDuelistAbilities.Active rangerActive(ServerPlayer player, int slot, String program) {
        Session session = SESSIONS.get(player.getUUID());
        Cast cast = session == null ? null : session.casts[slot];
        return cast != null && cast.ranger != null && cast.ranger.program.equals(program)
                && cast.level == player.serverLevel() && cast.end > cast.level.getGameTime() ? cast.ranger : null;
    }

    static void rangerRelease(Vec3 point) {
        Cast cast = SOUND_CAST.get();
        if (cast != null && (cast.ranger != null || cast.redesign != null)) {
            var release = com.rabpitz.classskilltree.registry.CombatSounds.Phase.RELEASE;
            if (cast.level.getGameTime() >= cast.nextSounds[release.ordinal()]) poseBeat(cast, point, 67);
            castSound(cast, point, release);
        }
    }

    static void rangerHudChanged(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session != null) session.dirty = true;
    }

    static void rangerTrail(ServerPlayer player, Vec3 from, Vec3 to, CombatChoreography.Motif motif,
                            CombatAbilityCatalog.Tone tone, int ticks, int stage) {
        rangerTrail(player, from, to, motif, tone, ticks, stage, 0);
    }

    static void rangerTrail(ServerPlayer player, Vec3 from, Vec3 to, CombatChoreography.Motif motif,
                            CombatAbilityCatalog.Tone tone, int ticks, int stage, int phase) {
        Vec3 delta = to.subtract(from);
        float length = (float) delta.length();
        if (length < .04F) return;
        float yaw = (float) Math.atan2(-delta.x, delta.z) * Mth.RAD_TO_DEG;
        float pitch = (float) -Math.atan2(delta.y, delta.horizontalDistance()) * Mth.RAD_TO_DEG;
        sendLocalCue(player.serverLevel(), rangerCue(player, 0, from, yaw, length, motif, tone,
                ticks, phase, Motion.TRAJECTORY, 0, stage, pitch));
    }

    static CombatPackets.Cue rangerCue(ServerPlayer player, int id, Vec3 point, float yaw, float radius,
                                        CombatChoreography.Motif motif, CombatAbilityCatalog.Tone tone,
                                        int ticks, int phase, Motion motion, int follow, int stage, float pitch) {
        return new CombatPackets.Cue(id == 0 ? ++nextId : id, point, yaw, radius, motif, tone,
                ticks, Math.max(1, ticks), phase, motion, follow, 0, stage, player.getId(), pitch,
                RangerDuelistAbilities.tier(player));
    }

    static int sendRangerPhase(ServerPlayer player, int id, Vec3 point, float yaw, float radius,
                               CombatChoreography.Motif motif, CombatAbilityCatalog.Tone tone, int duration,
                               int phase, Motion motion, int follow, int stage) {
        var cue = rangerCue(player, id, point, yaw, radius, motif, tone, duration, phase, motion, follow, stage, 0);
        sendLocalCue(player.serverLevel(), cue);
        return cue.id();
    }

    static void sendRangerBatch(ServerPlayer player, List<CombatPackets.Cue> cues) {
        if (cues.isEmpty()) return;
        for (ServerPlayer viewer : player.serverLevel().players()) {
            var visible = cues.stream().filter(cue -> viewer.distanceToSqr(cue.point()) <= VIEW_RANGE * VIEW_RANGE).toList();
            if (!visible.isEmpty())
                SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), new CombatPackets.CueBatch(visible));
        }
    }

    static long rangerReadyAt(ServerPlayer player, String id, int slot, long now) {
        return readyAt(player, id, slot, now);
    }

    static void cancelRedesignCue(ServerPlayer player, ServerLevel level, int id, Vec3 point,
                                  CombatChoreography.Motif motif, int stage) {
        if (id == 0) return;
        sendLocalCue(level, rangerCue(player, id, point, 0, 0, motif, CombatAbilityCatalog.Tone.GOLD, 0,
                0, Motion.LINK, 0, stage, 0));
    }

    static void rangerSetReady(ServerPlayer player, String id, int slot, long until) {
        CompoundTag saved = cooldowns(player, true);
        saved.putBoolean(BALANCED_COOLDOWNS, true);
        saved.putLong(id + slot, until);
    }

    static void queueRangerEffect(ServerPlayer player, Runnable action) {
        Session state = SESSIONS.get(player.getUUID());
        ServerLevel level = player.serverLevel();
        if (state != null) queueWarriorFollowup(state, () -> {
            if (player.isAlive() && player.serverLevel() == level) action.run();
        });
    }

    private static long treeReadyAt(ServerPlayer p, String id) {
        return cooldowns(p, false).getLong(id);
    }

    private static void setReadyAt(ServerPlayer p, Cast c, long tick) {
        CompoundTag saved = cooldowns(p, true);
        saved.putBoolean(BALANCED_COOLDOWNS, true);
        saved.putLong(c.specialization + c.slot, tick);
    }

    private static Vec3 point(ServerPlayer p, Ability a, float reach) {
        if (a.aim() == CombatAbilityCatalog.Aim.SELF) return p.position();
        boolean line = a.aim() == CombatAbilityCatalog.Aim.LINE;
        var hit = p.pick((line ? 12 : 21) + reach, 0, false);
        if (a.aim() == CombatAbilityCatalog.Aim.ALLY) {
            var ally = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.serverLevel(), p,
                    p.getEyePosition(), hit.getLocation(), new AABB(p.getEyePosition(), hit.getLocation()).inflate(1),
                    target -> target instanceof LivingEntity living && (SiegeClassSkills.allied(p, living)
                            || a.program().equals("orders") && SiegeClassSkills.enemy(living)));
            return ally == null ? p.position() : ally.getEntity().position();
        }
        if (line) {
            double d = Math.min(6 + reach * .5, hit.getLocation().distanceTo(p.getEyePosition()) / 2);
            return p.position().add(p.getLookAngle().multiply(d, 0, d));
        }
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) return hit.getLocation().add(0, 0.06, 0);
        return p.position().add(p.getLookAngle().multiply(8 + reach, 0, 8 + reach));
    }

    private static float radius(Cast c) {
        float base = c.ability.program().equals("heaven") ? JUDGMENT_HALF_WIDTH
                : c.ability.aim() == CombatAbilityCatalog.Aim.LINE ? 6 + c.slot
                : c.slot == 2 ? 9 : c.slot == 1 ? 6 : 5;
        return base + c.paid * c.evolution.reach();
    }

    private static void start(ServerPlayer player, Cast c) {
        Session s = session(player);
        if (c.specialization.equals("polearm_master")) {
            c.power = s.momentum;
            s.momentum = 0;
        }
        switch (c.ability.program()) {
            case "holy_fire" -> {
                c.threshold = 7;
                showMotion(c, Motion.ASCEND, 28);
            }
            case "benediction" -> showMotion(c, Motion.ASCEND, 24);
            case "heaven" -> {
                c.origin = player.position();
                showMotion(c, Motion.ASCEND, 24);
            }
            case "plating", "sword_guard", "riposte" -> c.guard = true;
            case "bargain" -> {
                float cost = Math.min(4, Math.max(0, player.getHealth() - 1));
                player.setHealth(player.getHealth() - cost);
                c.power = cost;
            }
            case "exit_wound", "ink" -> {
                c.origin = player.position();
                perform(player, c, "dash", 0);
            }
            case "one_breath", "lights_out" -> {
                c.threshold = 5;
                if (c.ability.program().equals("lights_out")) {
                    for (LivingEntity enemy : targets(c, 5, false, target ->
                            s.prepared.getOrDefault(target.getUUID(), 0L) > c.start))
                        c.targets().put(enemy.getUUID(), 1);
                    for (LivingEntity enemy : targets(c, 5 - c.targets().size(), false))
                        if (c.targets().size() < 5) c.targets().putIfAbsent(enemy.getUUID(), 1);
                    s.prepared.keySet().removeAll(c.targets().keySet());
                    c.reportedCount = c.targets().size();
                }
            }
            case "last_toll" -> c.threshold = 5;
            case "bounty", "carve", "focus_shot", "duel" -> {
                for (LivingEntity target : targets(c, 1, false)) c.targets().put(target.getUUID(), 0);
            }
            case "raise" -> CombatEchoes.grave(player, c.point, c.id, c.end, c.paid);
            case "march" -> CombatEchoes.march(player, c.point, c.id, c.end, c.paid);
            case "orders" -> CombatEchoes.order(player, c.point, c.end);
            default -> { }
        }
    }

    private static void customTick(ServerPlayer p, Session session, Cast c, int tick) {
        String program = c.ability.program();
        int end = c.durationTicks();
        switch (program) {
            case "holy_fire" -> {
                if (tick > 0 && tick % 20 == 0 && tick < end) {
                    c.point = p.position();
                    if (tick % 80 == 0) showMotion(c, Motion.WAVE, 17);
                    for (LivingEntity e : targets(c, 8, false, SiegeClassSkills::undead)) {
                        e.setSecondsOnFire(2);
                        hit(p, e, Math.max(2.5F, power(c, .23F)));
                    }
                }
            }
            case "heaven" -> heaven(p, c, tick);
            case "fissures" -> {
                if (tick == 20 || tick == 80 || tick == 140) {
                    c.yaw = tick == 20 ? c.baseYaw - 24 : tick == 80 ? c.baseYaw + 24
                            : c.recast ? c.recastYaw : c.baseYaw;
                    sendCue(c, c.start + tick, tick / 20);
                }
                if (tick == 40 || tick == 100 || tick == 160)
                    perform(p, c, tick == 160 ? "slam" : "pierce", tick / 20);
            }
            case "petals" -> {
                if (tick == 10 || tick == 31 || tick == 70) {
                    c.yaw = c.baseYaw + tick * 7.2f;
                    sendCue(c, c.start + tick, tick / 10);
                }
                if (tick == 20 || tick == 40 || tick == 80) perform(p, c, "petal", tick / 20);
                if (tick == end) perform(p, c, "slam", 4);
            }
            case "clockwork" -> {
                if (!c.guard && tick % 5 == 0 && p.distanceToSqr(c.point) < 1.25) {
                    c.guard = true;
                    c.yaw += 90;
                    sendCue(c, c.start + tick, 1);
                }
                if (tick > 0 && tick % 40 == 0 && tick < end) {
                    perform(p, c, "row", tick / 40);
                    c.yaw += 90;
                    sendCue(c, c.start + tick, tick / 40);
                }
                if (tick == end) perform(p, c, "slam", 6);
            }
            case "grave" -> {
                if (tick == 20) {
                    showMotion(c, Motion.SLASH, 16);
                    for (LivingEntity e : targets(c, 6, true)) SiegeSpecializations.applyAbilityMark(p, e);
                }
            }
            case "black_mass" -> {
                if (tick == end) {
                    for (LivingEntity e : targets(c, 6, false)) SiegeSpecializations.applyAbilityMark(p, e);
                } else if (tick > 0 && tick % 20 == 0) perform(p, c, "pull", 0);
            }
            case "last_toll" -> {
                c.point = p.position();
                c.yaw = p.getYRot();
                c.storm.tick(p, c.level.getGameTime());
            }
            case "knight_crown" -> {
                if (tick == end) perform(p, c, "slam", 4);
            }
            case "sword_guard" -> {
                if (c.power > 0) {
                    if (tick == c.guardTick + 7) perform(p, c, "cross", 2);
                    if (tick == Math.min(end, c.guardTick + 15)) perform(p, c, "cleave", 3);
                }
            }
            case "riposte" -> {
                if (tick == end && c.power > 0) perform(p, c, "cleave", 3);
            }
            case "plating" -> {
                if (tick == end) perform(p, c, "shove", 2);
            }
            case "one_breath", "lights_out" -> {
                if (tick == end && (c.recast || program.equals("lights_out")))
                    forSelected(c, e -> hit(p, e, power(c, 1.35f)));
            }
            case "exit_wound", "ink" -> {
                if (tick == end) {
                    perform(p, c, "cleave", 2);
                    if (c.recast && c.origin != null) {
                        c.point = c.origin;
                        perform(p, c, "strike", 1);
                    }
                }
            }
            case "anchor" -> {
                if (tick == 0 || tick == end - 20) {
                    anchoredEvolutionCue(c.level,c.point,c.yaw,4.5F,Motif.TETHER,Tone.RED,24,Motion.FORM,c.paid,p.getId());
                    anchoredEvolutionCue(c.level,c.point,c.yaw+35,5.5F,Motif.BLOOD_ARC,Tone.RED,22,Motion.ORBIT,c.paid,p.getId());
                }
                if (tick == end) {
                    boolean distant = p.distanceToSqr(c.point) > 36;
                    anchoredEvolutionCue(c.level,c.point,c.yaw,6.0F,Motif.REAVER_ARC,Tone.RED,22,
                            distant ? Motion.WAVE : Motion.PULL,c.paid,p.getId());
                    perform(p, c, distant ? "shove" : "pull", 2);
                }
            }
            case "trip", "trip_poison" -> {
                if (tick < end && tick % 10 == 0 && !c.guard) {
                    for (LivingEntity target : targets(c, 3, true)) {
                        c.guard = true;
                        effect(target, program.equals("trip") ? MobEffects.MOVEMENT_SLOWDOWN : MobEffects.POISON, 60, 1);
                        c.targets().put(target.getUUID(), 1);
                    }
                }
                if (tick == end && c.guard) forSelected(c, e -> hit(p, e, power(c, 1)));
            }
            case "bounty", "dividend", "volley", "nodes", "prism", "charge_fire", "charge_kiln", "charge_ice",
                    "thread", "brambles", "ledger", "drone", "rail", "weave", "forge", "blades", "glyphs",
                    "hunger", "carve", "focus_shot", "duel", "reave", "portal", "antidote" -> {
                if (tick != end) {
                    if (tick > 0 && tick % 40 == 0) switch (program) {
                        case "drone" -> perform(p, c, c.recast ? "shock" : "heal", 1);
                        case "nodes", "portal", "blades" -> { if (c.power > 0) perform(p, c, "cross", 1); }
                        case "charge_ice" -> perform(p, c, "chill", 1);
                        case "charge_kiln", "charge_fire" -> { if (c.power > 0) perform(p, c, "burn", 1); }
                        case "brambles" -> perform(p, c, "snare", 1);
                        default -> { }
                    }
                    return;
                }
                switch (program) {
                    case "bounty", "dividend" -> perform(p, c, c.power >= 2 ? "ward" : "rally", 2);
                    case "thread" -> perform(p, c, "heal", 2);
                    case "carve", "focus_shot", "duel" -> forSelected(c, e -> hit(p, e, power(c, 1.4f)));
                    case "drone" -> perform(p, c, c.recast ? "shock" : "heal", 2);
                    case "antidote" -> perform(p, c, c.recast ? "cleanse" : "poison", 2);
                    case "reave", "ledger" -> perform(p, c, c.recast && program.equals("ledger") ? "heal" : "drain", 2);
                    case "charge_fire", "charge_kiln" -> perform(p, c, c.school.equals("lightning") ? "shock" : "burn", 2);
                    case "charge_ice" -> perform(p, c, "chill", 2);
                    case "brambles" -> perform(p, c, "snare", 2);
                    case "prism", "volley", "portal", "rail" -> perform(p, c, "pierce", 2);
                    case "weave", "forge", "blades" -> perform(p, c, "cleave", 2);
                    case "glyphs" -> perform(p, c, c.recast ? "ward" : "cross", 2);
                    case "hunger" -> perform(p, c, "slam", 2);
                    default -> perform(p, c, "cross", 2);
                }
            }
            case "benediction", "bargain", "raise", "march", "orders" -> { }
            default -> throw new IllegalStateException("Unregistered ability " + program);
        }
    }

    private static void heaven(ServerPlayer p, Cast c, int tick) {
        if (c.origin != null) {
            float height = tick < 16 ? 2F * smooth(tick / 16F)
                    : tick < 75 ? 2F : 2F * (1F - smooth((tick - 75) / 24F));
            Vec3 held = c.origin.add(0, height, 0);
            if (tick % 2 == 0 && p.distanceToSqr(held) > (tick < 16 || tick > 75 ? .008 : .065))
                move(p, held);
            if (p.distanceToSqr(held) < 1) p.setDeltaMovement(Vec3.ZERO);
        }
        if (tick == 20) {
            showMotion(c, Motion.ASCEND, 48);
            for (LivingEntity enemy : judgmentTargets(c)) {
                enemy.setSecondsOnFire(4);
                if (SiegeClassSkills.lightMob(enemy) && (c.liftOrigins == null || c.liftOrigins.size() < JUDGMENT_LIFT_CAP)) {
                    c.targets().put(enemy.getUUID(), 1);
                    if (c.liftOrigins == null) c.liftOrigins = new HashMap<>();
                    c.liftOrigins.put(enemy.getUUID(), enemy.position());
                    effect(enemy, MobEffects.MOVEMENT_SLOWDOWN, 58, 6);
                }
            }
        }
        if (tick >= 20 && tick < 75 && tick % 2 == 0) forSelected(c, enemy -> {
            Vec3 lift = c.liftOrigins.get(enemy.getUUID());
            double wanted = lift.y + 10F * smooth(Mth.clamp((tick - 20) / 42F, 0F, 1F));
            double vertical = Mth.clamp((wanted - enemy.getY()) * .55 + .08, -.42, .42);
            if (vertical > 0 && !c.level.noCollision(enemy, enemy.getBoundingBox().move(0, vertical, 0))) vertical = 0;
            enemy.setDeltaMovement(Mth.clamp((lift.x - enemy.getX()) * .28, -.18, .18), vertical,
                    Mth.clamp((lift.z - enemy.getZ()) * .28, -.18, .18));
            enemy.hurtMarked = true;
        });
        if (tick == 75) {
            showMotion(c, Motion.FALL, 24);
            forSelected(c, enemy -> {
                enemy.setDeltaMovement(0, -1.15, 0);
                enemy.hurtMarked = true;
            });
        }
        if (tick == c.ability.ticks()) {
            showMotion(c, Motion.BURST, 16);
            strikeJudgment(p, c);
            if (c.origin != null) move(p, c.origin);
            c.level.playSound(null, BlockPos.containing(c.point), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, .55f, 1.3f);
        }
    }

    private static List<LivingEntity> judgmentTargets(Cast cast) {
        float half = radius(cast);
        AABB area = new AABB(cast.point, cast.point).inflate(half, 12, half);
        return cast.level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && SiegeClassSkills.enemy(e)
                && Math.abs(e.getX() - cast.point.x) <= half && Math.abs(e.getZ() - cast.point.z) <= half);
    }

    private static void strikeJudgment(ServerPlayer player, Cast cast) {
        List<LivingEntity> enemies = judgmentTargets(cast);
        int remaining = enemies.size();
        int strikes = Math.round(remaining * (.8F + .05F * cast.paid));
        int visuals = 8;
        float amount = power(cast, .68f);
        float slam = power(cast, 1.4f);
        var resolvedLift = new HashSet<UUID>();
        for (LivingEntity enemy : enemies) {
            if (strikes == 0) break;
            if (player.getRandom().nextInt(remaining--) >= strikes) continue;
            strikes--;
            if (visuals-- > 0) {
                sendLocalCue(cast.level, new CombatPackets.Cue(++nextId, enemy.position(), 0, 1,
                        CombatChoreography.Motif.JUDGMENT_BOLT, CombatAbilityCatalog.Tone.GOLD,
                        12, 12, 0, Motion.HOLY_STRIKE, 0));
                cast.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, enemy.getX(), enemy.getY() + 1.5,
                        enemy.getZ(), 12, .2, .7, .2, .02);
            }
            boolean lifted = cast.liftOrigins != null && cast.liftOrigins.containsKey(enemy.getUUID());
            if (lifted) resolvedLift.add(enemy.getUUID());
            hit(player, enemy, lifted ? amount + slam : amount);
        }
        forSelected(cast, enemy -> {
            if (!resolvedLift.contains(enemy.getUUID())) hit(player, enemy, slam);
        });
    }

    private static void releaseHolySlash(ServerPlayer player, Session session, Cast cast, LivingEntity primary, long now) {
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        if (session.holySlashes == null) session.holySlashes = new ArrayList<>();
        int reach = HOLY_SLASH_RANGE + 2 * cast.paid;
        session.holySlashes.add(new HolySlash(origin, forward(yaw), primary.getUUID(), now,
                power(cast, .64f), reach, 2.65F + .40F * cast.paid, new HashSet<>()));
        var packet = new CombatPackets.Cue(++nextId, origin, yaw, reach,
                CombatChoreography.Motif.HOLY_ARC, cast.ability.color(), reach, reach,
                0, Motion.HOLY_SLASH, 0, cast.visual.id(), cast.paid);
        sendLocalCue(cast.level, packet);
    }

    private static void tickHolySlashes(ServerPlayer player, Session session, long now) {
        if (session.holySlashes == null || session.holySlashes.isEmpty()) return;
        ServerLevel level = player.serverLevel();
        var targets = new ArrayList<LivingEntity>(TARGET_LIMIT);
        var type = net.minecraft.world.level.entity.EntityTypeTest.<Entity, LivingEntity>forClass(LivingEntity.class);
        for (var it = session.holySlashes.iterator(); it.hasNext();) {
            HolySlash slash = it.next();
            long time = Math.min(slash.reach(), now - slash.start());
            if (time <= 0 || (time & 1) != 0) continue;
            double previous = time - 2;
            Vec3 front = slash.origin().add(slash.direction().scale(time));
            Vec3 back = slash.origin().add(slash.direction().scale(previous));
            targets.clear();
            level.getEntities(type, new AABB(front, back).inflate(slash.width(), 2.4, slash.width()), e -> {
                if (!e.isAlive() || !SiegeClassSkills.enemy(e) || slash.hit().contains(e.getUUID())) return false;
                Vec3 offset = e.position().subtract(slash.origin());
                double along = offset.dot(slash.direction());
                return along >= previous && along <= time && Math.abs(offset.y) <= 2.4
                        && inLane(slash.origin(), slash.direction(), e.position(), slash.width());
            }, targets, TARGET_LIMIT);
            for (LivingEntity target : targets) {
                slash.hit().add(target.getUUID());
                push(target, slash.origin(), .75);
                if (SiegeClassSkills.undead(target) && target.getHealth() < player.getHealth())
                    SiegeSpecializations.banish(player, target, null);
                else if (!target.getUUID().equals(slash.primary())) hit(player, target, slash.amount());
            }
            if (time >= slash.reach()) it.remove();
        }
    }

    private record HolySlash(Vec3 origin, Vec3 direction, UUID primary, long start, float amount, int reach, float width, Set<UUID> hit) {}

    private static float smooth(float t) {
        return t * t * (3F - 2F * t);
    }

    private static void perform(ServerPlayer p, Cast c, String action, int beat) {
        Motion motion = switch (action) {
            case "dash", "shove", "guardbreak" -> Motion.WALL;
            case "slam" -> c.ability.shape() == CombatAbilityCatalog.Shape.GATE ? Motion.WALL : Motion.FALL;
            case "dash_cut", "cleave", "cross", "petal", "row" -> Motion.SLASH;
            case "pull", "snare" -> Motion.PULL;
            case "orbit" -> Motion.ORBIT;
            case "guard" -> Motion.WALL;
            case "ward", "heal", "cleanse", "rally", "orders", "pact" -> Motion.RISE;
            case "pierce", "shock" -> Motion.BOLT;
            case "poison", "burn" -> Motion.FAN;
            default -> Motion.WAVE;
        };
        if (c.specialization.equals("sapper") && c.slot < 2) {
            var motif = c.slot == 0 && action.equals("burn") ? CombatChoreography.Motif.FUSES
                    : action.equals("cross") ? CombatChoreography.Motif.FUSE_COIL : CombatChoreography.Motif.CHARGES;
            Motion effect = action.equals("cross") || action.equals("burn") ? Motion.FAN : Motion.BURST;
            anchoredEvolutionCue(c.level, c.point, c.yaw, radius(c), motif, c.ability.color(),
                    action.equals("slam") ? 26 : 18, effect, c.paid, p.getId(), c.visual.id());
            castSound(c, c.point, com.rabpitz.classskilltree.registry.CombatSounds.Phase.RELEASE);
        } else {
            showMotion(c, motion, motion == Motion.WALL || motion == Motion.FALL ? 24 : 16);
        }
        if (action.equals("dash") || action.equals("dash_cut")) {
            Vec3 dir = forward(c.yaw);
            Vec3 from = p.position();
            Vec3 last = null;
            for (int d = 1; d <= 4 + c.paid; d++) {
                Vec3 next = from.add(dir.scale(d));
                if (!canMove(p, next)) break;
                last = next;
            }
            if (last != null && move(p, last))
                WarriorRework.trail(p,from,p.position(),CombatChoreography.Motif.DASH_TRAIL,c.ability.color(),13,c.paid);
            if (action.equals("dash")) return;
        }
        if (action.equals("orders")) {
            CombatEchoes.order(p, c.point, c.end);
            return;
        }
        boolean allies = action.equals("haste") || action.equals("rally") || action.equals("heal")
                || action.equals("cleanse") || action.equals("ward");
        if (allies) {
            float restore = Mth.clamp((2F + c.baseDamage * .19F + c.power * .4F) * c.evolution.multiplier(c.paid),
                    4F, (c.slot == 2 ? 16F : 12F) + 2 * c.paid);
            int blessing = (c.slot == 2 ? 100 : 75) + c.paid * 15;
            for (LivingEntity ally : sample(c, 8, e -> e == p || SiegeClassSkills.allied(p, e))) {
                switch (action) {
                    case "haste" -> effect(ally, MobEffects.MOVEMENT_SPEED, 65, 1);
                    case "rally" -> effect(ally, MobEffects.DAMAGE_BOOST, 85, 0);
                    case "heal" -> ally.heal(restore);
                    case "cleanse" -> {
                        ally.removeEffect(MobEffects.POISON);
                        ally.removeEffect(MobEffects.WITHER);
                        ally.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    }
                    case "ward" -> effect(ally, MobEffects.DAMAGE_RESISTANCE, blessing, c.slot == 2 ? 1 : 0);
                    default -> { }
                }
            }
            burst(c, ParticleTypes.END_ROD, beat);
            return;
        }
        boolean line = c.ability.aim() == CombatAbilityCatalog.Aim.LINE || action.equals("pierce")
                || action.equals("petal") || action.equals("row");
        boolean cross = action.equals("cross");
        boolean pull = action.equals("pull");
        boolean shove = action.equals("shove") || action.equals("slam");
        float damage = power(c, SpecializationDamage.actionFactor(action));
        if (c.specialization.equals("blood_reaver") && c.slot < 2) damage *= 4.0F;
        float yaw = c.yaw + (cross ? 90 : 0);
        Vec3 f = forward(yaw);
        List<LivingEntity> enemies = sample(c, TARGET_LIMIT, target ->
                SiegeClassSkills.enemy(target) && (!action.equals("holy") || SiegeClassSkills.undead(target))
                        && (!(line || cross) || inLane(c.point, f, target.position(), action.equals("pierce") ? 1.2 : 2.0)));
        float landed = 0;
        for (LivingEntity enemy : enemies) {
            if (pull || shove) push(enemy, c.point, pull ? -0.7 : c.slot == 2 ? .95 : .65);
            switch (action) {
                case "burn" -> enemy.setSecondsOnFire(4);
                case "chill" -> {
                    enemy.setTicksFrozen(Math.max(enemy.getTicksFrozen(), 95));
                    effect(enemy, MobEffects.MOVEMENT_SLOWDOWN, 55, 1);
                }
                case "snare" -> effect(enemy, MobEffects.MOVEMENT_SLOWDOWN, 55, 2);
                case "poison" -> effect(enemy, MobEffects.POISON, 85, 1);
                case "guardbreak" -> effect(enemy, MobEffects.WEAKNESS, 80, 0);
                case "pact" -> effect(enemy, MobEffects.GLOWING, 45, 0);
                default -> { }
            }
            if (hit(p, enemy, damage)) {
                landed += damage;
                String element = switch (action) {
                    case "burn" -> "fire";
                    case "chill" -> "ice";
                    case "shock" -> "lightning";
                    case "holy" -> "holy";
                    default -> !c.affinity.isEmpty() && !c.specialization.equals("necromancer") ? c.affinity
                            : c.specialization.equals("spellblade") ? c.school : "";
                };
                if (!c.affinity.isEmpty() && !c.specialization.equals("necromancer")) element = c.affinity;
                if (!element.isEmpty()) SkillTreeEvents.reactionElement(p, enemy, element, damage, 100, .65f, c.ability.name());
            }
        }
        if (action.equals("drain") && landed > 0) p.heal(Math.min(6, landed * .12f));
        if (landed==0) castSound(c,c.point,com.rabpitz.classskilltree.registry.CombatSounds.Phase.MISS);
        if (beat > 0 && beat != c.lastSoundBeat) {
            c.lastSoundBeat = beat;
            var layer = switch (action) {
                case "burn" -> SoundEvents.BLAZE_SHOOT;
                case "chill" -> SoundEvents.GLASS_BREAK;
                case "shock" -> SoundEvents.TRIDENT_THUNDER;
                case "snare", "pull" -> SoundEvents.CHAIN_PLACE;
                case "slam", "guardbreak" -> SoundEvents.ANVIL_LAND;
                case "pierce" -> SoundEvents.CROSSBOW_SHOOT;
                default -> c.slot == 2 ? SoundEvents.NOTE_BLOCK_BASEDRUM.value() : SoundEvents.AMETHYST_BLOCK_CHIME;
            };
            c.level.playSound(null, BlockPos.containing(c.point), layer, SoundSource.PLAYERS,
                    c.slot == 2 ? .65F : .40F, 1.08F + (beat % 3) * .1F);
        }
        burst(c, switch (action) {
            case "burn" -> ParticleTypes.FLAME;
            case "chill" -> ParticleTypes.SNOWFLAKE;
            case "shock" -> ParticleTypes.ELECTRIC_SPARK;
            case "poison", "snare" -> ParticleTypes.HAPPY_VILLAGER;
            case "slam" -> ParticleTypes.EXPLOSION;
            default -> ParticleTypes.CRIT;
        }, beat);
    }

    private static void burst(Cast c, net.minecraft.core.particles.ParticleOptions particle, int beat) {
        c.level.sendParticles(particle, c.point.x, c.point.y + .45, c.point.z,
                c.slot == 2 ? 14 : 8, radius(c) * .25, .35, radius(c) * .25, .025);
        if (c.slot != 2 || c.level.getGameTime() < c.end)
            c.level.playSound(null, BlockPos.containing(c.point), c.slot == 2 ? ultimateSound(c) : SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, .58f, 1.03f + (beat % 4) * .12f);
    }

    private static void playCueSound(Cast cast, boolean finale) {
        var sound = cast.specialization.equals("dark_knight") ? (finale ? SoundEvents.WITHER_SHOOT : SoundEvents.BELL_BLOCK)
                : finale || cast.slot == 2 ? ultimateSound(cast) : switch (cast.ability.shape()) {
                    case BLADES, CRESCENT, CROSS, PETAL -> SoundEvents.PLAYER_ATTACK_SWEEP;
                    case GATE, PYLONS, FISSURE -> SoundEvents.ANVIL_LAND;
                    case RAIL -> SoundEvents.CROSSBOW_SHOOT;
                    case SEAL, HALO -> SoundEvents.EVOKER_PREPARE_ATTACK;
                    case WINGS -> SoundEvents.PHANTOM_FLAP;
                    default -> SoundEvents.AMETHYST_BLOCK_CHIME;
                };
        cast.level.playSound(null, BlockPos.containing(cast.point), sound, SoundSource.PLAYERS,
                cast.slot == 2 ? 1.10F : .84F, finale ? .83F : cast.slot == 2 ? .74F : 1.14F);
    }

    private static net.minecraft.sounds.SoundEvent ultimateSound(Cast c) {
        return switch (c.ability.color()) {
            case GOLD -> SoundEvents.BEACON_ACTIVATE;
            case SILVER -> SoundEvents.ANVIL_LAND;
            case ORANGE -> SoundEvents.GENERIC_EXPLODE;
            case RED -> SoundEvents.WITHER_SHOOT;
            case CYAN -> SoundEvents.TRIDENT_THUNDER;
            case VIOLET -> SoundEvents.ENDERMAN_TELEPORT;
            case PINK -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case GREEN -> SoundEvents.EVOKER_CAST_SPELL;
        };
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !eligible(player)) return;
        Session s = SESSIONS.get(player.getUUID());
        if (s == null) return;
        if (s.specialization.equals("sword_saint") && WarriorRework.parry(player, event)) return;
        boolean undead = event.getSource().getEntity() instanceof LivingEntity e && SiegeClassSkills.undead(e);
        if (s.specialization.equals("holy_knight") && undead) {
            if (s.casts[2] != null) event.setCanceled(true);
            else event.setAmount(event.getAmount() * .70f);
        }
        long now = player.serverLevel().getGameTime();
        for (Cast cast : s.casts) {
            if (cast == null || cast.level != player.serverLevel() || now >= cast.end) continue;
            if (cast.warrior != null) WarriorRework.incoming(player, cast.warrior, event);
            else if (cast.ability.program().equals("plating")) {
                cast.power = Math.min(8, cast.power + event.getAmount() * .4f);
                event.setAmount(event.getAmount() * .60f);
            } else if (cast.ability.program().equals("riposte") && cast.guard && event.getAmount() > 0
                    && event.getSource().getEntity() instanceof LivingEntity attacker && SiegeClassSkills.enemy(attacker)
                    && attacker.distanceToSqr(cast.point) <= radius(cast) * radius(cast)) {
                cast.guard = false;
                cast.power = Math.min(8, event.getAmount() * .5f);
                cast.reportedCount = 1;
                cast.threshold = 1;
                s.dirty = true;
                player.displayClientMessage(Component.literal("Mirror Duel | Counter charged").withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stunnedAttack(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity e && WarriorRework.stunned(e))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void stunnedMovement(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!WarriorRework.stunned(e)) return;
        if (e instanceof net.minecraft.world.entity.Mob mob) mob.getNavigation().stop();
        e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
        e.hurtMarked = true;
    }

    @SubscribeEvent
    public static void heal(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && eligible(p) && SiegeSpecializations.rank(p) > 0
                && SiegeSpecializations.specialization(p).equals("holy_knight"))
            event.setAmount(event.getAmount() * 1.22f);
    }

    @SubscribeEvent
    public static void shield(ShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || (event.getDamageSource().getEntity() == null)) return;
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.casts[1] == null || !s.casts[1].ability.program().equals("sword_guard")) return;
        Cast c = s.casts[1];
        if (!c.guard) return;
        c.guard = false;
        c.point = event.getDamageSource().getEntity().position();
        c.power = Math.min(8, event.getBlockedDamage() * .5f);
        c.guardTick = (int) (p.serverLevel().getGameTime() - c.start);
        perform(p, c, "cleave", 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void recordMeleeAttempt(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getTarget() instanceof LivingEntity target) || !SiegeClassSkills.enemy(target)) return;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        session.swingTarget = target.getId();
        session.swingTick = player.serverLevel().getGameTime();
    }

    static boolean isMeleeHit(LivingDamageEvent event, ServerPlayer player) {
        var source = event.getSource();
        if (source.getDirectEntity() != player || source instanceof SpellDamageSource
                || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypes.THORNS)) return false;
        if (source.is(DamageTypes.PLAYER_ATTACK)) return true;
        Session session = SESSIONS.get(player.getUUID());
        return session != null && session.swingTarget == event.getEntity().getId()
                && session.swingTick == player.serverLevel().getGameTime();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer damaged && event.getAmount() > 0) {
            GreatKnightAegis.reduce(damaged,event);
            Session victim = SESSIONS.get(damaged.getUUID());
            if (victim != null && victim.specialization.equals("polearm_master") && eligible(damaged))
                WarriorRework.gainBloodlust(damaged, victim.warrior, event.getAmount());
        }
        if (generatedDamage != 0 || event.getAmount() <= 0 || !(event.getEntity().level() instanceof ServerLevel)
                || !SiegeClassSkills.enemy(event.getEntity()) || !(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || !eligible(p)) return;
        LivingEntity target = event.getEntity();
        boolean melee = isMeleeHit(event, p);
        boolean projectile = event.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile;
        String school = event.getSource() instanceof SpellDamageSource spell && spell.spell() != null
                && spell.spell().getSchoolType() != null ? spell.spell().getSchoolType().getId().getPath() : "";
        boolean undead = SiegeClassSkills.undead(target);
        if (melee && s.specialization.equals("assassin") && fromBehind(p, target)) {
            long time = p.serverLevel().getGameTime();
            if (s.prepared.size() >= 12) s.prepared.values().removeIf(expires -> expires <= time);
            if (s.prepared.size() < 12 || s.prepared.containsKey(target.getUUID()))
                s.prepared.put(target.getUUID(), time + 400);
        }
        if (school.equals("fire")) {
            Arm phoenix = s.arms.get("mage_phoenix_master_passive");
            if (phoenix != null && phoenix.activeUntil == 0 && phoenix.firePending) {
                phoenix.firePending = false;
                treeProgress(p, "mage_phoenix_master_passive", phoenix.count + 1, 10);
                if (phoenix.count == 10) SkillTreeEvents.combatPhoenix(p, target, event.getAmount());
            }
        }
        if (s.specialization.equals("holy_knight") && undead) event.setAmount(event.getAmount() * 1.15f);
        if (!melee && !projectile && school.isEmpty()) return;
        if (melee || projectile) WarriorRework.passives(p, s.specialization, s.warrior, target, melee, event);
        if (melee && s.specialization.equals("spellblade")) {
            for (int slot = s.casts.length - 1; slot >= 0; slot--) {
                Cast infusion = s.casts[slot];
                if (infusion == null || infusion.affinity.isEmpty()
                        || infusion.level != p.serverLevel() || infusion.level.getGameTime() >= infusion.end) continue;
                elementalWeaponHit(p, target, event, s, infusion);
                break;
            }
        }
        for (Cast c : s.casts) {
            if (c == null || c.level != p.serverLevel() || c.level.getGameTime() >= c.end) continue;
            if (c.warrior != null) {
                if (melee && (c.warrior.threshold() > 0 || c.warrior.program.equals("warrior_frenzy")
                        || PlaytestTechniques.meleeProc(c.warrior))) {
                    float landed = Math.min(event.getAmount(), target.getHealth());
                    queueWarriorFollowup(s, () -> withCastAudio(c,()->WarriorRework.attack(p, c.warrior, target, landed)));
                }
                continue;
            }
            switch (c.ability.program()) {
                case "holy_fire" -> {
                    if (!melee || !undead) continue;
                    int count = c.reportedCount + 1;
                    c.reportedCount = count >= 7 ? 0 : count;
                    c.threshold = 7;
                    s.dirty = true;
                    p.displayClientMessage(Component.literal(count >= 7
                            ? "Sevenfold Purification | " + SkillEvolution.sevenfoldPercent(c.paid) + "% strike"
                            : "Sevenfold Purification | " + count + "/7").withStyle(ChatFormatting.GOLD), true);
                    if (count >= 7) {
                        event.setAmount(event.getAmount() * SkillEvolution.sevenfoldPercent(c.paid) / 100F);
                        if (c.paid > 0) evolutionCue(c.level, target.position(), p.getYRot(), 2.2F + c.paid,
                                CombatChoreography.Motif.PYRE, c.ability.color(), 16, Motion.ASCEND, c.paid);
                        c.level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 1, target.getZ(), 16, .3, .45, .3, .04);
                    }
                }
                case "benediction" -> {
                    if (!melee) continue;
                    long now = p.serverLevel().getGameTime();
                    if (now < c.nextProc) continue;
                    c.nextProc = now + 1;
                    releaseHolySlash(p, s, c, target, now);
                }
                case "last_toll" -> {
                    long now = c.level.getGameTime();
                    if (melee && now < c.end && c.storm.swing(p, target, now, power(c, .70F))) {
                        event.setAmount(event.getAmount() + power(c, c.storm.combo() == 0 ? .52F : .28F));
                        c.reportedCount = c.storm.combo();
                        s.dirty = true;
                    }
                }
                case "knight_crown" -> {
                    if (!melee || c.reportedCount >= 3 || p.serverLevel().getGameTime() < c.nextProc) continue;
                    c.nextProc = p.serverLevel().getGameTime() + 8;
                    c.reportedCount++;
                    c.threshold = 3;
                    c.point = target.position();
                    c.yaw = p.getYRot() + (c.reportedCount % 2) * 45;
                    perform(p, c, "cross", c.reportedCount);
                    s.dirty = true;
                }
                case "one_breath" -> {
                    if (melee && !c.recast && c.targets().size() < 5 && c.targets().putIfAbsent(target.getUUID(), 1) == null) {
                        c.reportedCount = c.targets().size();
                        c.level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + .9, target.getZ(), 5, .2, .26, .2, .01);
                        s.dirty = true;
                    }
                }
                case "bargain" -> {
                    float reach = 5 + c.paid * c.evolution.reach();
                    if (!school.isEmpty() && p.distanceToSqr(c.point) < reach * reach)
                        event.setAmount(event.getAmount() * (1 + c.power * .1F * c.evolution.multiplier(c.paid)));
                }
                case "carve", "focus_shot", "duel", "bounty" -> {
                    if ((melee || projectile) && c.targets().containsKey(target.getUUID())) charge(p, c, school, 1);
                }
                case "charge_fire", "charge_kiln" -> {
                    if (school.equals("fire") || school.equals("lightning")) charge(p, c, school, 1);
                }
                case "charge_ice" -> {
                    if (school.equals("ice") || school.equals("aqua")) charge(p, c, school, 1);
                }
                case "brambles" -> { if (school.equals("nature")) charge(p, c, school, 1); }
                case "ledger" -> { if (school.equals("blood")) charge(p, c, school, event.getAmount() * .1f); }
                case "reave" -> {
                    if (!melee) continue;
                    if (c.targets().size() < 8 && c.targets().putIfAbsent(target.getUUID(), 1) == null) charge(p, c, school, .8f);
                    queueWarriorFollowup(s, () -> WarriorRework.bleedSlash(p,s.warrior,target,c.paid));
                }
                case "volley", "nodes", "prism", "portal", "rail" -> { if (projectile) charge(p, c, school, 1); }
                case "weave", "forge", "blades", "dividend" -> charge(p, c, school, .7f);
                case "hunger" -> {
                    if (target.distanceToSqr(c.point) <= radius(c) * radius(c)) charge(p, c, school, .7f);
                }
                default -> { }
            }
        }
    }

    private static void elementalWeaponHit(ServerPlayer player, LivingEntity target, LivingDamageEvent event,
                                           Session session, Cast cast) {
        float bonus = event.getAmount() * (.25F + .10F * cast.paid);
        event.setAmount(event.getAmount() + bonus);
        long now = cast.level.getGameTime();
        if (now < cast.nextAffinityHit) return;
        cast.nextAffinityHit = now + (cast.slot == 2 ? 8 : 5);
        Vec3 impact = target.position().add(0, target.getBbHeight() * .55, 0);
        var motif = cast.elementMesh != null ? cast.elementMesh : switch (cast.affinity) {
            case "fire" -> CombatChoreography.Motif.CINDERS;
            case "ice" -> CombatChoreography.Motif.GLACIER;
            case "lightning" -> CombatChoreography.Motif.CONDUIT_ARC;
            case "nature" -> CombatChoreography.Motif.BRAMBLES;
            case "blood" -> CombatChoreography.Motif.CRESCENT;
            case "holy" -> CombatChoreography.Motif.HOLY_ARC;
            case "ender" -> CombatChoreography.Motif.ECLIPSE;
            case "evocation" -> CombatChoreography.Motif.RUNES;
            case "aqua" -> CombatChoreography.Motif.WATERCREST;
            case "abyssal" -> CombatChoreography.Motif.CHAINS;
            case "eldritch" -> CombatChoreography.Motif.EYE;
            default -> CombatChoreography.Motif.PRISM;
        };
        anchoredEvolutionCue(cast.level, impact, player.getYRot(), 1.2F + .28F * cast.paid + .7F * cast.slot,
                motif, cast.tone(), 10 + 2 * cast.paid, cast.slot == 2 ? Motion.BURST : Motion.SLASH,
                cast.paid, player.getId(), cast.visual.id());
        if (cast.slot == 1) effect(player, MobEffects.DAMAGE_RESISTANCE, 30 + 10 * cast.paid, 0);
        queueWarriorFollowup(session, () -> {
            if (target.isAlive() && target.level() == player.level())
                SkillTreeEvents.reactionElement(player, target, cast.affinity, bonus, 100, .65F, cast.ability.name());
            if (cast.slot == 2 && cast.level == player.level()) {
                var bounds = new AABB(impact, impact).inflate(2.1 + .45 * cast.paid);
                int remaining = 6;
                for (var enemy : cast.level.getEntitiesOfClass(LivingEntity.class, bounds, SiegeClassSkills::enemy)) {
                    if (enemy == target || !hit(player, enemy, bonus * 2F)) continue;
                    SkillTreeEvents.reactionElement(player, enemy, cast.affinity, bonus, 80, .55F, cast.ability.name());
                    if (--remaining == 0) break;
                }
            }
        });
    }

    private static void charge(ServerPlayer p, Cast c, String school, float amount) {
        long time = p.serverLevel().getGameTime();
        if (time < c.nextProc) return;
        c.nextProc = time + 3;
        if (!school.isEmpty() && !c.school.isEmpty() && !c.school.equals(school)) amount += .5f;
        if (!school.isEmpty() && c.affinity.isEmpty()) c.school = school;
        c.power = Math.min(8, c.power + amount);
    }

    private static float snapshotAbilityPower(ServerPlayer player) {
        var stats = SkillTreeServer.totalStats(player);
        double weapon = Mth.clamp(player.getAttributeValue(Attributes.ATTACK_DAMAGE), 4D, 36D);
        double build = switch (SkillTreeServer.path(player)) {
            case "archer" -> 8D + .32D * weapon
                    + 8D * Mth.clamp(stats.projectileDamage() + .55D * stats.throwDamage(), 0D, 2.6D);
            case "mage" -> 8D * Mth.clamp(SiegeClassSkills.specializationSpellPower(player), .65D, 4D)
                    + 6D * Mth.clamp(stats.magicDamage(), 0D, 2.8D);
            case "rogue" -> Math.max(7D, weapon) + 7D * Mth.clamp(stats.meleeDamage(), 0D, 2.4D);
            default -> weapon + 6D * Mth.clamp(stats.meleeDamage(), 0D, 2.4D);
        };
        return (float) Mth.clamp(build + 2D + 2D * SiegeSpecializations.rank(player), 10D, 56D);
    }

    static int cooldownTicks(Ability ability, int paid) {
        if (GreatKnightAegis.PROGRAM.equals(ability.program()) || GreatKnightCombo.PROGRAM.equals(ability.program()))
            return ability.cooldown() * 20;
        return ability.cooldown() * (20 - paid);
    }

    private static float power(Cast c, float scale) {
        float slotScale = SpecializationDamage.slotFactor(c.slot, c.level.getGameTime() >= c.end);
        return (c.baseDamage + Math.min(8, c.power)) * scale * slotScale * c.evolution.multiplier(c.paid);
    }

    static boolean hit(ServerPlayer p, LivingEntity e, float amount) {
        if (!e.isAlive() || !SiegeClassSkills.enemy(e) || e.level() != p.level()) return false;
        generatedDamage++;
        try {
            boolean landed=e.hurt(p.damageSources().indirectMagic(p, p), amount);
            if (landed) damageAudio(p,e);
            return landed;
        } finally {
            generatedDamage--;
        }
    }

    static boolean generated() { return generatedDamage != 0; }
    static boolean generatedPhysical() { return generatedPhysicalDamage != 0; }

    static void queuePhysicalHit(ServerPlayer player, LivingEntity target, float amount) {
        Session s = SESSIONS.get(player.getUUID());
        if (s != null) queueWarriorFollowup(s, () -> physicalHit(player, target, amount));
    }

    private static void queueWarriorFollowup(Session s, Runnable followup) {
        if (s.warriorFollowups.size() < 12) s.warriorFollowups.add(followup);
    }

    static boolean physicalHit(ServerPlayer p, LivingEntity e, float amount) {
        if (!e.isAlive() || !SiegeClassSkills.enemy(e) || e.level() != p.level() || amount <= 0) return false;
        int immunity = e.invulnerableTime;
        generatedDamage++;
        generatedPhysicalDamage++;
        try {
            e.invulnerableTime = 0;
            boolean landed=e.hurt(p.damageSources().playerAttack(p), amount);
            if (landed) damageAudio(p,e);
            return landed;
        } finally {
            e.invulnerableTime = Math.max(immunity, e.invulnerableTime);
            generatedPhysicalDamage--;
            generatedDamage--;
        }
    }

    static float bloodCriticalBonus(ServerPlayer player) {
        Session s = SESSIONS.get(player.getUUID());
        var ult = s == null ? null : s.casts[2];
        return ult != null && ult.warrior != null && ult.warrior.program.equals("warrior_frenzy")
                && player.serverLevel() == ult.level && player.serverLevel().getGameTime() < ult.end ? .30F : 0;
    }

    private static void withCastAudio(Cast cast,Runnable action) {
        Cast previous=SOUND_CAST.get();
        SOUND_CAST.set(cast);
        try {
            action.run();
        } finally {
            restoreCastAudio(previous);
        }
    }

    private static void restoreCastAudio(Cast previous) {
        if (previous==null) SOUND_CAST.remove();
        else SOUND_CAST.set(previous);
    }

    private static void damageAudio(ServerPlayer player,LivingEntity hit) {
        Cast cast=SOUND_CAST.get();
        if (cast==null || cast.casterId!=player.getId() || cast.level!=player.serverLevel()) return;
        cast.connected=true;
        if (cast.level.getGameTime()>=cast.nextSounds[com.rabpitz.classskilltree.registry.CombatSounds.Phase.IMPACT.ordinal()])
            poseBeat(cast,hit.position(),66);
        castSound(cast,hit.position(),com.rabpitz.classskilltree.registry.CombatSounds.Phase.IMPACT);
    }

    private static void poseBeat(Cast cast,Vec3 point,int marker) {
        if (cast.level.players().isEmpty()) return;
        sendLocalCue(cast.level,new CombatPackets.Cue(++nextId,point,cast.yaw,0,cast.visual.motif(),
                cast.ability.color(),11,11,marker,marker==67?Motion.FORM:Motion.SLASH,0,
                cast.visual.id(),cast.paid,cast.casterId));
    }

    private static void castSound(Cast cast,Vec3 point,com.rabpitz.classskilltree.registry.CombatSounds.Phase phase) {
        long now=cast.level.getGameTime();
        int index=phase.ordinal();
        if (now<cast.nextSounds[index]) return;
        cast.nextSounds[index]=now+5;
        com.rabpitz.classskilltree.registry.CombatSounds.play(cast.level,point,cast.visual.id(),phase,cast.casterId,cast.paid);
    }

    private static List<LivingEntity> targets(Cast c, int cap, boolean line) {
        return targets(c, cap, line, e -> true);
    }

    private static List<LivingEntity> targets(Cast c, int cap, boolean line, java.util.function.Predicate<LivingEntity> extra) {
        Vec3 f = line ? forward(c.yaw) : Vec3.ZERO;
        return sample(c, cap, e -> SiegeClassSkills.enemy(e) && (!line || inLane(c.point, f, e.position(), 2.35 + c.paid * .35)) && extra.test(e));
    }

    private static List<LivingEntity> sample(Cast c, int cap, java.util.function.Predicate<LivingEntity> accept) {
        if (cap <= 0) return List.of();
        double r = radius(c);
        var box = new AABB(c.point, c.point).inflate(r, c.ability.program().equals("heaven") ? 12 : 4, r);
        var out = new ArrayList<LivingEntity>(cap);
        var type = net.minecraft.world.level.entity.EntityTypeTest.<Entity, LivingEntity>forClass(LivingEntity.class);
        c.level.getEntities(type, box, e -> e.isAlive() && accept.test(e), out, cap);
        return out;
    }

    private static void forSelected(Cast c, java.util.function.Consumer<LivingEntity> consumer) {
        if (c.counts == null) return;
        for (UUID id : c.counts.keySet()) {
            if (c.level.getEntity(id) instanceof LivingEntity enemy && enemy.isAlive()
                    && SiegeClassSkills.enemy(enemy) && enemy.distanceToSqr(c.point) <= 1024)
                consumer.accept(enemy);
        }
    }

    private static boolean inLane(Vec3 center, Vec3 forward, Vec3 point, double halfWidth) {
        return Math.abs((point.x - center.x) * forward.z - (point.z - center.z) * forward.x) <= halfWidth;
    }

    private static Vec3 forward(float yaw) {
        return new Vec3(-Mth.sin(yaw * Mth.DEG_TO_RAD), 0, Mth.cos(yaw * Mth.DEG_TO_RAD));
    }

    static boolean move(ServerPlayer p, Vec3 pos) {
        if (!canMove(p, pos)) return false;
        p.teleportTo(pos.x, pos.y, pos.z);
        p.fallDistance = 0;
        return true;
    }

    static boolean canMove(ServerPlayer p, Vec3 pos) {
        var level = p.serverLevel();
        BlockPos block = BlockPos.containing(pos);
        return level.hasChunkAt(block) && level.getWorldBorder().isWithinBounds(block)
                && pos.y >= level.getMinBuildHeight() && pos.y <= level.getMaxBuildHeight() - 2
                && level.noCollision(p, p.getBoundingBox().move(pos.subtract(p.position())));
    }

    private static boolean fromBehind(ServerPlayer p, LivingEntity target) {
        Vec3 offset = p.position().subtract(target.position()).multiply(1, 0, 1).normalize();
        return forward(target.getYRot()).dot(offset) < -.55;
    }

    private static void effect(LivingEntity target, MobEffect effect, int ticks, int amp) {
        target.addEffect(new MobEffectInstance(effect, ticks, amp, false, true));
    }

    private static void push(LivingEntity target, Vec3 center, double distance) {
        if (!SiegeClassSkills.lightMob(target)) return;
        Vec3 away = target.position().subtract(center).multiply(1, 0, 1).normalize().scale(distance);
        target.push(away.x, distance > 0 ? .12 : .04, away.z);
        target.hurtMarked = true;
    }

    private static final class Session {
        private List<Ability> kit = List.of();
        private List<String> equipment = List.of();
        private String specialization = "";
        private final Cast[] casts = new Cast[3];
        private final EvolutionEffects.Pending[] evolutionPulses = new EvolutionEffects.Pending[3];
        private final Map<String, Arm> arms = new HashMap<>();
        private final Map<UUID, Long> prepared = new HashMap<>();
        private final WarriorRework.Passive warrior = new WarriorRework.Passive();
        private final List<Runnable> warriorFollowups = new ArrayList<>();
        private List<HolySlash> holySlashes;
        private ServerLevel level;
        private long nextInput;
        private long nextHudRequest;
        private long lastRefresh = Long.MIN_VALUE;
        private long hudCheck;
        private long companionNextCast;
        private int companionNextSlot;
        private int momentum;
        private int swingTarget;
        private long swingTick = Long.MIN_VALUE;
        private boolean dirty = true;

        private Session(ServerLevel level) { this.level = level; }
    }

    private static final class Arm {
        private int activeDuration;
        private final long expires;
        private final int duration;
        private long activeUntil;
        private int count;
        private int threshold;
        private int cooldown;
        private boolean firePending;
        private Arm(long expires, int duration) {
            this.expires = expires;
            this.duration = duration;
        }
    }

    private static final class Cast {
        private final int id;
        private final Ability ability;
        private final CombatChoreography.Profile visual;
        private final SkillEvolution.Profile evolution;
        private final DeathKnightStorm storm;
        private WarriorRework.Cast warrior;
        private RangerDuelistAbilities.Active ranger;
        private RedesignCombat.Active redesign;
        private final int slot;
        private final String specialization;
        private final ServerLevel level;
        private final int casterId;
        private final float baseDamage;
        private final int paid;
        private final long start;
        private long end;
        private Vec3 point;
        private float yaw;
        private final float baseYaw;
        private float recastYaw;
        private int nextBeat;
        private boolean recast;
        private Vec3 origin;
        private Set<UUID> viewers;
        private Map<UUID, Integer> counts;
        private Map<UUID, Vec3> liftOrigins;
        private int reportedCount;
        private int threshold;
        private float power;
        private boolean guard;
        private int guardTick;
        private long nextProc;
        private long lastMotion = Long.MIN_VALUE;
        private long lastAccent = Long.MIN_VALUE;
        private int visualBeat;
        private int lastSoundBeat = -1;
        private final long[] nextSounds = new long[com.rabpitz.classskilltree.registry.CombatSounds.Phase.values().length];
        private boolean connected;
        private String school = "";
        private String affinity = "";
        private CombatChoreography.Motif elementMesh;
        private long nextAffinityHit;

        private CombatAbilityCatalog.Tone tone() {
            return switch (affinity) {
                case "fire" -> CombatAbilityCatalog.Tone.ORANGE;
                case "ice", "aqua", "technomancy" -> CombatAbilityCatalog.Tone.CYAN;
                case "lightning", "holy" -> CombatAbilityCatalog.Tone.GOLD;
                case "nature" -> CombatAbilityCatalog.Tone.GREEN;
                case "blood" -> CombatAbilityCatalog.Tone.RED;
                case "ender", "abyssal", "eldritch" -> CombatAbilityCatalog.Tone.VIOLET;
                case "evocation" -> CombatAbilityCatalog.Tone.SILVER;
                default -> ability.color();
            };
        }

        private Cast(int id, Ability ability, int slot, String specialization, ServerLevel level, Vec3 point, float yaw,
                     long start, int casterId, float baseDamage, int paid) {
            this.id = id;
            this.ability = ability;
            this.visual = CombatChoreography.profile(specialization, slot);
            this.evolution = SkillEvolution.get(specialization, slot);
            this.storm = ability.program().equals("last_toll") ? new DeathKnightStorm(paid) : null;
            this.slot = slot;
            this.specialization = specialization;
            this.level = level;
            this.casterId = casterId;
            this.baseDamage = baseDamage;
            this.paid = paid;
            this.point = point;
            this.yaw = yaw;
            this.baseYaw = yaw;
            this.start = start;
            this.end = start + (storm == null ? ability.ticks() : (12 + 2 * paid) * 20);
        }

        private int durationTicks() { return (int) (end - start); }

        private int cooldownTicks() {
            if (redesign != null) return redesign.cooldown;
            return ranger == null ? CombatAbilities.cooldownTicks(ability, paid) : ranger.cooldown;
        }

        private Map<UUID, Integer> targets() {
            if (counts == null) counts = new java.util.LinkedHashMap<>();
            return counts;
        }
    }
}
