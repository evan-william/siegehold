package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Ability;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "classskilltree")
public final class RangerDuelistAbilities {
    private static final String SOUL = "CST_SoulHarvest";
    private static final UUID SOUL_ATTACK = UUID.fromString("01d51659-ed6e-4c6f-a721-57f9d935f2ee");
    private static final String MARK = "CST_VulnerableUntil";
    private static final String MARK_START = "CST_VulnerableFrom";
    static final String FAR_PROJECTILE = "CSTFarSightArrow";
    private static final String SHADOW = "CST_EchoDraw";
    private static final String RELEASE = "CST_RangerShot";
    private static final String FEAST_ARROW = "CST_FeastArrow";
    private static final String CLAIMED = "CST_SoulClaimed";
    private static final float[] DEADEYE = {20, 22, 24, 30};
    private static final float[] SKY_BASE = {.40F, .60F, .80F, 1.20F};
    private static final float[] SKY_STEP = {.04F, .05F, .06F, .09F};
    private static final float[] FAR_DAMAGE = {1, 1.5F, 2, 3};
    private static final float[] SHRAPNEL = {.15F, .20F, .25F, .30F};
    private static final Map<UUID, ArrayDeque<BoltFlight>> FLIGHTS = new HashMap<>();
    private static final Map<UUID, ArrayDeque<FarFlight>> FAR_FLIGHTS = new HashMap<>();
    private static final Map<UUID, HarvestWindow> HARVEST = new HashMap<>();
    private static UUID reapTarget;

    private static final class BoltFlight {
        final ServerLevel level;
        final Vec3 direction;
        final float damage;
        final int stage;
        final Set<UUID> hit = new HashSet<>();
        Vec3 head, lastHit;
        double remaining;
        BoltFlight(ServerLevel level, Vec3 from, Vec3 end, float damage, int stage) {
            this.level = level;
            head = from;
            direction = end.subtract(from).normalize();
            remaining = from.distanceTo(end);
            this.damage = damage;
            this.stage = stage;
        }
    }

    private static final class FarFlight {
        final SpectralArrow projectile;
        final long expires;
        final float damage;
        final int stage;
        final Set<UUID> hit = new HashSet<>();
        Vec3 previous;
        double remaining = 96;

        FarFlight(SpectralArrow projectile, long expires, float damage, int stage) {
            this.projectile = projectile;
            this.expires = expires;
            this.damage = damage;
            this.stage = stage;
            previous = projectile.position();
        }
    }

    private static final class HarvestWindow {
        final ServerLevel level;
        final long close;
        int individual, total, overflow;
        Vec3 lastOrigin;

        HarvestWindow(ServerPlayer player, long close) {
            level = player.serverLevel();
            this.close = close;
        }
    }

    private RangerDuelistAbilities() {}

    static boolean handles(Ability ability) {
        return ability.program().startsWith("ranger_") || ability.program().startsWith("soul_eater_");
    }

    static int tier(ServerPlayer player) {
        return Mth.clamp(SiegeSpecializations.rank(player) - 1, 0, 3);
    }

    static final class Active {
        final String program;
        final Ability ability;
        final int tier, stage, duration, cooldown, slot;
        final float attack;
        final long start;
        final long[] previous = new long[2];
        final boolean[] used = new boolean[2];
        final List<Target> targets;
        final Set<UUID> splash = new HashSet<>();
        final Map<UUID, Integer> fragments = new HashMap<>();
        final Set<UUID> hits = new HashSet<>();
        int pips, queued, shots, targetId, fireAt = -1, rigId, idleUntil, closingUntil;
        final int[] cannonIds = new int[3];
        long cost;
        long lastShot = Long.MIN_VALUE;
        boolean released, feastCasting;
        Vec3 rigMount, arcHead;
        float arrowDamage;
        double distance;
        Vec3 aim;
        Vec3 origin;
        Active(Ability ability, int tier, int stage, int slot, int duration, int cooldown,
               float attack, long start, List<Target> targets) {
            this.ability = ability;
            this.program = ability.program();
            this.tier = tier;
            this.stage = stage;
            this.duration = duration;
            this.cooldown = cooldown;
            this.slot = slot;
            this.attack = attack;
            this.start = start;
            this.targets = targets;
        }
    }

    private static final class Target {
        final UUID id;
        Vec3 position;
        Target(LivingEntity entity) {
            id = entity.getUUID();
            position = entity.position();
        }
    }

    static Active prepare(ServerPlayer player, Ability ability, int slot, int stage, long now) {
        String program = ability.program();
        List<Target> targets = List.of();
        int duration = ability.ticks();
        if (program.equals("ranger_signal") || program.equals("ranger_salute")) {
            double radius = program.equals("ranger_signal") ? 40 : 45;
            targets = enemies(player, player.position(), radius).stream()
                    .filter(entity -> vulnerable(entity, now))
                    .sorted(Comparator.comparingDouble(player::distanceToSqr))
                    .limit(12).map(Target::new).toList();
            if (targets.isEmpty()) {
                player.displayClientMessage(Component.literal("No marked targets in range."), true);
                return null;
            }
            duration = program.equals("ranger_signal") ? 32 : 36 + (targets.size() - 1) * 3;
        }
        boolean soul = program.startsWith("soul_eater_");
        Active feast = soul ? CombatAbilities.rangerActive(player, 2, "soul_eater_feast") : null;
        if (program.equals("soul_eater_slash")) duration = 18;
        if (program.equals("soul_eater_reap")) duration = 17;
        long balance = souls(player);
        long cost = !soul ? 0 : slot == 2 ? balance / 2 : feast != null ? 1 : slot == 0 ? 5 : 15;
        if (soul && (balance < cost || slot == 2 && balance < 50)) {
            player.displayClientMessage(Component.literal("Not enough souls (" + balance + ")."), true);
            return null;
        }
        Vec3 direction = Vec3.directionFromRotation(0, player.getYRot());
        if (program.equals("soul_eater_reap") && !CombatAbilities.canMove(player, player.position().add(direction.scale(.3)))) {
            player.displayClientMessage(Component.literal("Soul Reap needs a clear path."), true);
            return null;
        }
        Active state = new Active(ability, tier(player), stage, slot, duration,
                (feast != null && slot < 2 ? 1 : ability.cooldown()) * 20,
                (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE), now, targets);
        state.aim = direction;
        state.origin = player.position();
        state.arrowDamage = cachedArrow(player);
        if (soul) {
            state.cost = cost;
            state.feastCasting = feast != null;
            setSouls(player, balance - cost);
            if (feast != null && slot < 2) feast.used[slot] = true;
        }
        return state;
    }

    static void start(ServerPlayer player, Active active, long now) {
        if (active.program.equals("soul_eater_feast")) {
            for (int slot = 0; slot < 2; slot++) {
                active.previous[slot] = CombatAbilities.rangerReadyAt(player, "soul_duelist", slot, now);
                CombatAbilities.rangerSetReady(player, "soul_duelist", slot, now + 20);
            }
        }
        if (active.program.equals("ranger_signal") || active.program.equals("ranger_salute"))
            sound(player, player.position(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), 1F, 1.1F);
        if (active.program.equals("ranger_signal")) {
            Vec3 tip = active.origin.add(0, 13, 0);
            trail(player, active.origin.add(0, 1.7, 0), tip, Motif.HORIZON_FIRE_BOLT, Tone.GOLD, 10, active.stage);
            phase(player, 0, tip, player.getYRot(), 1.1F, Motif.SIGNAL_BANNER, Tone.GOLD, 34, 32, Motion.LINK, 0, active.stage);
        }
        if (active.program.equals("ranger_salute")) {
            for (int i = 0; i < active.cannonIds.length; i++) {
                Vec3 mount = cannonMount(active, i);
                active.cannonIds[i] = phase(player, 0, mount, yaw(active.origin.subtract(mount)), 1.6F,
                        Motif.SALUTE_CANNON, Tone.GOLD, 18, 32, Motion.LINK, 0, active.stage);
            }
        }
        if (active.program.equals("soul_eater_slash") || active.program.equals("soul_eater_reap")) {
            Vec3 hand = player.getEyePosition().add(active.aim.scale(.7)).add(0, -.4, 0);
            for (int i = 0; i < Math.min(3, active.cost); i++) {
                Vec3 center = player.position().add(active.aim.yRot((i - 1) * 1.3F).scale(.86)).add(0, .65 + i * .18, 0);
                trail(player, center, hand, Motif.SOUL_WISP, Tone.CYAN, 8 + i * 2, active.stage);
            }
            if (active.program.equals("soul_eater_reap")) {
                Vec3 end = clip(player, player.position(), player.position().add(active.aim.scale(8)));
                trail(player, player.position(), end, Motif.SOUL_REAP_TRAIL, Tone.CYAN, 12, active.stage);
            }
        }
    }

    static boolean tick(ServerPlayer player, Active active, int age) {
        switch (active.program) {
            case "ranger_horizon" -> horizon(player, active, age);
            case "ranger_signal" -> {
                if (age == 4 || age == 14 || age == 24) lock(player, active, age);
                if (age == 12 || age == 22 || age == 32) volley(player, active);
            }
            case "ranger_salute" -> {
                if (age >= 12 && (age - 12) % 3 == 0 && (age - 12) / 3 < active.targets.size()) {
                    int index = (age - 12) / 3;
                    Target target = active.targets.get(index);
                    update(player, target);
                    Vec3 mount = cannonMount(active, index % 3);
                    phase(player, active.cannonIds[index % 3], mount, yaw(target.position.subtract(mount)), 1.6F,
                            Motif.SALUTE_CANNON, Tone.GOLD, 6, 33, Motion.LINK, 0, active.stage);
                }
                int fire = age - 18;
                if (fire >= 0 && fire % 3 == 0 && fire / 3 < active.targets.size()) {
                    int index = fire / 3;
                    Target target = active.targets.get(index);
                    update(player, target);
                    Vec3 mount = cannonMount(active, index % 3);
                    float angle = yaw(target.position.subtract(mount));
                    phase(player, active.cannonIds[index % 3], mount, angle, 1.6F,
                            Motif.SALUTE_CANNON, Tone.GOLD, 20, 35, Motion.LINK, 0, active.stage);
                    trail(player, mount.add(0, 1.5, 0), target.position.add(0, .15, 0), Motif.SALUTE_SHELL, Tone.GOLD, 11, active.stage);
                    cue(player, target.position, 3.5F, Motif.SALUTE_BLAST, Tone.ORANGE, 11, Motion.WAVE, active.stage);
                    CombatAbilities.rangerRelease(mount);
                    sound(player, mount, SoundEvents.GENERIC_EXPLODE, .88F, .68F);
                }
                int impact = age - 29;
                if (impact >= 0 && impact % 3 == 0 && impact / 3 < active.targets.size())
                    cannon(player, active, active.targets.get(impact / 3), impact / 3, false);
                int burst = age - 36;
                if (burst >= 0 && burst % 3 == 0 && burst / 3 < active.targets.size())
                    cannon(player, active, active.targets.get(burst / 3), burst / 3, true);
            }
            case "soul_eater_slash" -> {
                if (age == 10) {
                    active.released = true;
                    active.arcHead = player.position().add(0, .9, 0);
                    Vec3 end = clip(player, active.arcHead, active.arcHead.add(active.aim.scale(10)));
                    active.distance = active.arcHead.distanceTo(end);
                    CombatAbilities.rangerRelease(active.arcHead);
                    trail(player, active.arcHead, end, active.feastCasting ? Motif.FEAST_CRESCENT : Motif.SOUL_BLUE_ARC,
                            Tone.CYAN, Math.max(1, (int) Math.ceil(active.distance / 1.25)), active.stage);
                    sound(player, active.arcHead, SoundEvents.TRIDENT_RIPTIDE_2, .9F, .84F);
                }
                if (age > 10 && active.distance > .001) slashStep(player, active);
            }
            case "soul_eater_reap" -> {
                if (age == 13) CombatAbilities.rangerRelease(player.position());
                if (age > 12 && age <= 17) {
                    active.released = true;
                    reap(player, active);
                }
            }
            case "soul_eater_feast" -> {
                if (age == 18) {
                    CombatAbilities.rangerRelease(player.position());
                    cue(player, player.position().add(0, .2, 0), 1.4F, Motif.SOUL_CINDER, Tone.CYAN, 18, Motion.RISE, active.stage);
                    sound(player, player.position(), SoundEvents.WITHER_AMBIENT, .72F, .64F);
                }
            }
            default -> { }
        }
        return age < active.duration;
    }

    static void finish(ServerPlayer player, Active active, long now) {
        if (active.program.equals("ranger_horizon") && active.rigId != 0)
            phase(player, active.rigId, active.rigMount, player.getYRot(), 1.45F,
                    Motif.NAIL_CROSSBOW, Tone.ORANGE, 8, 37, Motion.LINK, 0, active.stage);
        if (active.program.equals("ranger_salute")) {
            for (int i = 0; i < active.cannonIds.length; i++)
                if (active.cannonIds[i] != 0)
                    phase(player, active.cannonIds[i], cannonMount(active, i), player.getYRot(), 1.6F,
                            Motif.SALUTE_CANNON, Tone.GOLD, 12, 37, Motion.LINK, 0, active.stage);
        }
        if ((active.program.equals("soul_eater_slash") || active.program.equals("soul_eater_reap")) && !active.released
                && now < active.start + active.duration && active.cost > 0) {
            setSouls(player, Math.min(Long.MAX_VALUE - active.cost, souls(player)) + active.cost);
        }
        if (!active.program.equals("soul_eater_feast")) return;
        if (player.isAlive())
            cue(player, player.position(), 1, Motif.SOUL_CINDER, Tone.CYAN, 14, Motion.RISE, active.stage);
        for (int slot = 0; slot < 2; slot++) {
            long restored = active.used[slot] ? now + (slot == 0 ? 300 : 400) : Math.max(now, active.previous[slot]);
            CombatAbilities.rangerSetReady(player, "soul_duelist", slot, restored);
        }
    }

    private static void lock(ServerPlayer player, Active active, int age) {
        var cues = new ArrayList<com.rabpitz.classskilltree.network.CombatPackets.Cue>(active.targets.size() * 2);
        for (Target target : active.targets) {
            update(player, target);
            cues.add(batchCue(player, target.position, 1.5F, Motif.SIGNAL_BRACKETS, Tone.GOLD, 13, Motion.LINK, active.stage));
            cues.add(batchCue(player, target.position, 1.5F, Motif.SIGNAL_ARROWS, Tone.GOLD, 8, Motion.FALL, active.stage));
        }
        CombatAbilities.sendRangerBatch(player, cues);
    }

    private static void volley(ServerPlayer player, Active active) {
        CombatAbilities.rangerRelease(player.position());
        Set<UUID> hit = new HashSet<>();
        var cues = new ArrayList<com.rabpitz.classskilltree.network.CombatPackets.Cue>(active.targets.size());
        for (Target lock : active.targets) {
            for (LivingEntity enemy : player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                    AABB.ofSize(lock.position.add(0, 1, 0), 3, 5, 3), SiegeClassSkills::enemy)) {
                if (hit.add(enemy.getUUID()))
                    CombatAbilities.physicalHit(player, enemy, active.arrowDamage * active.ability.ratio("main", active.tier));
            }
            cues.add(batchCue(player, lock.position, 1.5F, Motif.SIGNAL_BRACKETS, Tone.GOLD, 9, Motion.BURST, active.stage));
        }
        CombatAbilities.sendRangerBatch(player, cues);
        sound(player, player.position(), SoundEvents.ARROW_HIT, .95F, .85F);
    }

    private static Vec3 cannonMount(Active active, int index) {
        return active.origin.add(active.aim.yRot(index == 0 ? 1.0472F : index == 1 ? -1.0472F : (float) Math.PI)
                .scale(index == 2 ? 5 : 6.5));
    }

    private static Vec3 shrapnel(Vec3 center, int index, int piece) {
        double angle = Math.PI / 3 * piece + index * 1.77;
        return center.add(Math.cos(angle) * (3.65 + .38 * piece), 0, Math.sin(angle) * (3.65 + .38 * piece));
    }

    private static void cannon(ServerPlayer player, Active active, Target lock, int index, boolean fragments) {
        if (!fragments) {
            float damage = active.arrowDamage * active.ability.ratio("main", active.tier);
            for (LivingEntity enemy : enemies(player, lock.position, 3.5)) {
                UUID id = enemy.getUUID();
                if (id.equals(lock.id)) {
                    CombatAbilities.physicalHit(player, enemy, damage);
                } else if (active.targets.stream().noneMatch(target -> target.id.equals(id)) && active.splash.add(id)) {
                    CombatAbilities.physicalHit(player, enemy, damage * .5F);
                }
            }
            cue(player, lock.position, 3.5F, Motif.SALUTE_BLAST, Tone.ORANGE, 23, Motion.BURST, active.stage);
            cue(player, lock.position, 3.5F, Motif.SALUTE_SHRAPNEL, Tone.GOLD, 8, Motion.FAN, active.stage);
            sound(player, lock.position, SoundEvents.GENERIC_EXPLODE, 1.15F, .62F);
            return;
        }
        var cues = new ArrayList<com.rabpitz.classskilltree.network.CombatPackets.Cue>(6);
        for (int piece = 0; piece < 6; piece++) {
            Vec3 point = shrapnel(lock.position, index, piece);
            for (LivingEntity enemy : enemies(player, point, 1.2)) {
                UUID id = enemy.getUUID();
                int count = active.fragments.getOrDefault(id, 0);
                if (count < 3) {
                    active.fragments.put(id, count + 1);
                    CombatAbilities.physicalHit(player, enemy, active.arrowDamage * SHRAPNEL[active.tier]);
                }
            }
            cues.add(batchCue(player, point, 1.2F, Motif.SALUTE_SHRAPNEL, Tone.ORANGE, 12, Motion.BURST, active.stage));
        }
        CombatAbilities.sendRangerBatch(player, cues);
        sound(player, lock.position, SoundEvents.FIREWORK_ROCKET_BLAST, .60F, 1.38F);
    }

    private static LivingEntity lockHorizon(ServerPlayer player, Vec3 muzzle) {
        return enemies(player, player.position(), 40).stream()
                .filter(target -> clip(player, muzzle, target.getBoundingBox().getCenter())
                        .distanceToSqr(target.getBoundingBox().getCenter()) < .01)
                .min(Comparator.comparingDouble((LivingEntity entity) -> -entity.getHealth())
                        .thenComparingDouble(player::distanceToSqr).thenComparingInt(LivingEntity::getId)).orElse(null);
    }

    private static void horizon(ServerPlayer player, Active active, int age) {
        if (age >= active.duration) return;
        if (active.queued == 0) {
            if (active.rigId == 0) return;
            if (age == active.idleUntil)
                phase(player, active.rigId, active.rigMount, player.getYRot(), 1.45F, Motif.NAIL_CROSSBOW,
                        Tone.ORANGE, 58, 36, Motion.LINK, 0, active.stage);
            if (age == active.closingUntil) {
                phase(player, active.rigId, active.rigMount, player.getYRot(), 1.45F, Motif.NAIL_CROSSBOW,
                        Tone.ORANGE, 12, 37, Motion.LINK, 0, active.stage);
                active.rigId = 0;
            }
            return;
        }
        if (active.fireAt < 0) {
            if (age % 4 != 0) return;
            Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
            Vec3 mount = player.position().add(forward.yRot(-1.5708F).scale(1.90)).subtract(forward.scale(.30)).add(0, 1.10, 0);
            LivingEntity target = lockHorizon(player, mount);
            if (target == null) return;
            active.rigMount = mount;
            active.targetId = target.getId();
            active.fireAt = age + 38;
            active.rigId = phase(player, active.rigId, mount, player.getYRot(), 1.45F, Motif.NAIL_CROSSBOW,
                    Tone.ORANGE, 12, 32, Motion.LINK, 0, active.stage);
            sound(player, mount, SoundEvents.CROSSBOW_LOADING_START, .8F, .72F);
            return;
        }
        int remaining = active.fireAt - age;
        LivingEntity target = player.serverLevel().getEntity(active.targetId) instanceof LivingEntity entity
                && entity.isAlive() && player.distanceToSqr(entity) <= 1600 ? entity : null;
        float direction = target == null ? player.getYRot() : yaw(target.getBoundingBox().getCenter().subtract(active.rigMount));
        if (remaining == 26 || remaining == 18) {
            phase(player, active.rigId, active.rigMount, direction, 1.45F, Motif.NAIL_CROSSBOW,
                    Tone.ORANGE, remaining == 26 ? 8 : 18, remaining == 26 ? 33 : 34, Motion.LINK, 0, active.stage);
        }
        if (remaining <= 0) {
            active.fireAt = -1;
            if (target == null || clip(player, active.rigMount, target.getBoundingBox().getCenter())
                    .distanceToSqr(target.getBoundingBox().getCenter()) >= .01)
                target = lockHorizon(player, active.rigMount);
            if (target == null) return;
            active.queued--;
            active.idleUntil = age + 8;
            active.closingUntil = age + 60;
            Vec3 aim = target.getBoundingBox().getCenter().subtract(active.rigMount);
            Vec3 end = clip(player, active.rigMount, active.rigMount.add(aim.normalize().scale(Math.min(48, aim.length() + 6))));
            float damage = cachedArrow(player) * active.ability.ratio("main", active.tier);
            var flights = FLIGHTS.computeIfAbsent(player.getUUID(), key -> new ArrayDeque<>());
            flights.addLast(new BoltFlight(player.serverLevel(), active.rigMount, end, damage, active.stage));
            phase(player, active.rigId, active.rigMount, yaw(aim), 1.45F, Motif.NAIL_CROSSBOW,
                    Tone.ORANGE, 8, 35, Motion.LINK, 0, active.stage);
            trail(player, active.rigMount, end, Motif.HORIZON_FIRE_BOLT, Tone.ORANGE,
                    Math.max(1, (int) Math.ceil(active.rigMount.distanceTo(end) / 2.4)), active.stage);
            CombatAbilities.rangerRelease(active.rigMount);
            sound(player, active.rigMount, SoundEvents.CROSSBOW_SHOOT, 1.05F, .68F);
        }
    }

    static void tickFlights(ServerPlayer player) {
        flushHarvest(player);
        tickFarFlights(player);
        var flights = FLIGHTS.get(player.getUUID());
        if (flights == null) return;
        var it = flights.iterator();
        while (it.hasNext()) {
            BoltFlight bolt = it.next();
            if (bolt.level != player.serverLevel() || !player.isAlive()) {
                it.remove();
                continue;
            }
            double length = Math.min(2.4, bolt.remaining);
            Vec3 next = clip(player, bolt.head, bolt.head.add(bolt.direction.scale(length)));
            if (bolt.head.distanceToSqr(next) > .0001) {
                for (LivingEntity enemy : lane(player, bolt.head, next, .6, .6)) {
                    if (bolt.hit.add(enemy.getUUID()) && CombatAbilities.physicalHit(player, enemy, bolt.damage)) {
                        bolt.lastHit = enemy.position();
                        cue(player, enemy.position().add(0, .8, 0), .62F, Motif.RANGER_GLASS_SPARK, Tone.ORANGE, 7, Motion.LINK, bolt.stage);
                    }
                }
            }
            bolt.remaining -= length;
            boolean blocked = bolt.head.distanceToSqr(next) + .001 < length * length;
            bolt.head = next;
            if (blocked || bolt.remaining <= .001) {
                Vec3 impact = bolt.lastHit == null ? bolt.head : bolt.lastHit;
                for (LivingEntity enemy : enemies(player, impact, 3))
                    if (bolt.hit.add(enemy.getUUID())) CombatAbilities.physicalHit(player, enemy, bolt.damage);
                cue(player, impact, 3, Motif.HORIZON_CRATER, Tone.ORANGE, 30, Motion.BURST, bolt.stage);
                sound(player, impact, SoundEvents.GENERIC_EXPLODE, .90F, .77F);
                it.remove();
            }
        }
        if (flights.isEmpty()) FLIGHTS.remove(player.getUUID());
    }

    static void cancelFlights(ServerPlayer player) {
        FLIGHTS.remove(player.getUUID());
        var far = FAR_FLIGHTS.remove(player.getUUID());
        if (far != null) for (FarFlight flight : far) flight.projectile.discard();
        HARVEST.remove(player.getUUID());
    }

    static void clearFlights() {
        FLIGHTS.clear();
        for (var flights : FAR_FLIGHTS.values())
            for (FarFlight flight : flights) flight.projectile.discard();
        FAR_FLIGHTS.clear();
        HARVEST.clear();
    }

    private static void slashStep(ServerPlayer player, Active active) {
        double length = Math.min(1.25, active.distance);
        Vec3 next = clip(player, active.arcHead, active.arcHead.add(active.aim.scale(length)));
        for (LivingEntity target : lane(player, active.arcHead, next, 2.5, 1.5))
            if (active.hits.add(target.getUUID()) &&
                    CombatAbilities.physicalHit(player, target, active.attack * active.ability.ratio("main", active.tier)))
                cue(player, target.position().add(0, 1, 0), .85F, Motif.RANGER_GLASS_SPARK, Tone.CYAN, 7, Motion.LINK, active.stage);
        active.arcHead = next;
        active.distance -= length;
    }

    private static void reap(ServerPlayer player, Active active) {
        Vec3 from = player.position();
        for (int step = 0; step < 8 && active.distance < 8; step++) {
            if (!CombatAbilities.move(player, player.position().add(active.aim.scale(.2)))) break;
            active.distance += .2;
        }
        Vec3 to = player.position();
        if (from.distanceToSqr(to) < .0001) return;
        for (LivingEntity entity : lane(player, from.add(0, 1, 0), to.add(0, 1, 0), 1.2, 1.25)) {
            if (!active.hits.add(entity.getUUID())) continue;
            float ratio = active.ability.ratio("main", active.tier) + Mth.clamp(entity.getMaxHealth() - player.getMaxHealth(), 0, 500) / 100F;
            UUID previous = reapTarget;
            reapTarget = entity.getUUID();
            try {
                CombatAbilities.physicalHit(player, entity, active.attack * ratio);
            } finally {
                reapTarget = previous;
            }
        }
        trail(player, from, to, active.feastCasting ? Motif.FEAST_REAP_TRAIL : Motif.SOUL_REAP_TRAIL,
                Tone.CYAN, active.feastCasting ? 24 : 12, active.stage);
    }

    static void launch(Projectile arrow, ServerPlayer player) {
        if (!arrow.getPersistentData().contains(FEAST_ARROW))
            arrow.getPersistentData().putBoolean(FEAST_ARROW,
                    CombatAbilities.rangerActive(player, 2, "soul_eater_feast") != null);
        String id = SiegeSpecializations.specialization(player);
        if (!id.equals("sharpshooter") && !id.equals("volley_captain")) return;
        if (arrow.getPersistentData().contains(RELEASE) || arrow.getPersistentData().contains(SHADOW)) return;
        CompoundTag release = new CompoundTag();
        release.putDouble("x", arrow.getX());
        release.putDouble("y", arrow.getY());
        release.putDouble("z", arrow.getZ());
        Vec3 velocity = arrow.getDeltaMovement();
        float base = arrow instanceof AbstractArrow vanilla
                ? (float) Math.max(1, Math.ceil(vanilla.getBaseDamage() * velocity.length())) : cachedArrow(player);
        release.putFloat("damage", base);
        arrow.getPersistentData().put(RELEASE, release);
        persistent(player).putFloat("CST_LastArrowDamage", base);
        Active sky = CombatAbilities.rangerActive(player, 2, "ranger_skyline");
        if (sky != null && sky.shots != (int) player.serverLevel().getGameTime()) {
            sky.shots = (int) player.serverLevel().getGameTime();
            if (arrow.getDeltaMovement().lengthSqr() > .0001)
                phase(player, 0, arrow.position(), player.getYRot(), 1.02F,
                        Motif.HORIZON_FIRE_BOLT, Tone.RED, 100, 38, Motion.LINK, arrow.getId(), sky.stage);
        }
        Active far = CombatAbilities.rangerActive(player, 1, "ranger_far");
        if (far != null) registerFarShot(player, far, arrow.position(), velocity, base);
        Active echo = CombatAbilities.rangerActive(player, 1, "ranger_echo");
        if (echo == null || !(arrow instanceof AbstractArrow original) || velocity.lengthSqr() == 0) return;
        int tick = (int) player.serverLevel().getGameTime();
        if (echo.shots != 0 && echo.shots == tick) return;
        echo.shots = tick;
        for (int side : new int[]{-1, 1}) {
            Arrow shadow = new Arrow(player.serverLevel(), player);
            shadow.getPersistentData().putFloat(SHADOW, base * .5F);
            shadow.setBaseDamage(original.getBaseDamage() * .5);
            shadow.pickup = AbstractArrow.Pickup.DISALLOWED;
            Vec3 sideOffset = velocity.multiply(1, 0, 1).normalize().yRot((float) (Math.PI / 2)).scale(.45 * side);
            Vec3 start = arrow.position().add(sideOffset);
            shadow.setPos(start.x, start.y, start.z);
            shadow.setDeltaMovement(velocity.yRot(.0698F * side));
            player.serverLevel().addFreshEntity(shadow);
            trail(player, start, start.add(shadow.getDeltaMovement().scale(3)), Motif.FAR_SIGHT_BOLT, Tone.CYAN, 8, echo.stage);
        }
    }

    @SubscribeEvent
    public static void fastDraw(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || CombatAbilities.rangerActive(player, 1, "ranger_echo") == null) return;
        accelerateDraw(event);
    }

    public static void accelerateDraw(LivingEntityUseItemEvent.Tick event) {
        int elapsed = event.getEntity().getTicksUsingItem();
        if (event.getItem().getItem() instanceof BowItem && elapsed == 3)
            event.setDuration(Math.max(1, event.getDuration() - 17));
        if (event.getItem().getItem() instanceof CrossbowItem && elapsed == 4)
            event.setDuration(Math.max(1, event.getDuration() - Math.max(0, CrossbowItem.getChargeDuration(event.getItem()) - 4)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || event.getAmount() <= 0) return;
        LivingEntity target = event.getEntity();
        long now = level.getGameTime();
        if (vulnerable(target, now)) event.setAmount(event.getAmount() * 2F);
        var direct = event.getSource().getDirectEntity();
        if (direct instanceof AbstractArrow arrow) {
            if (arrow.getPersistentData().getBoolean(FEAST_ARROW)) event.setAmount(event.getAmount() * 1.5F);
        } else if (event.getSource().getEntity() instanceof ServerPlayer p
                && CombatAbilities.rangerActive(p, 2, "soul_eater_feast") != null) {
            event.setAmount(event.getAmount() * 1.5F);
        }
        if (!(direct instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof ServerPlayer player)
                || !SiegeClassSkills.enemy(target) || CombatAbilities.generated()) return;
        CompoundTag tag = arrow.getPersistentData();
        if (tag.contains(RELEASE) && SiegeSpecializations.specialization(player).equals("volley_captain")) {
            mark(player, target, now);
            return;
        }
        if (!tag.contains(RELEASE) || !SiegeSpecializations.specialization(player).equals("sharpshooter")) return;
        CompoundTag shot = tag.getCompound(RELEASE);
        Vec3 from = new Vec3(shot.getDouble("x"), shot.getDouble("y"), shot.getDouble("z"));
        double distance = Math.round(from.distanceTo(arrow.position()) * 10) / 10.0;
        float blocks = (float) Mth.clamp(distance - 10, 0, 30);
        int tier = tier(player);
        if (blocks > 0) {
            float bonus = DEADEYE[tier] * blocks;
            event.setAmount(event.getAmount() * (1 + bonus / 100F));
            Active horizon = CombatAbilities.rangerActive(player, 0, "ranger_horizon");
            if (horizon != null && ++horizon.pips == 2) {
                horizon.pips = 0;
                horizon.queued = Math.min(2, horizon.queued + 1);
            }
            long last = persistent(player).getLong("CST_LastDeadeyeCue");
            if (last == 0 || now - last >= 4) {
                persistent(player).putLong("CST_LastDeadeyeCue", now);
                int stage = SiegeSpecializations.paidLevels(player, 0);
                cue(player, target.position().add(0, 1, 0), 1.2F, Motif.DEAD_EYE_SIGIL,
                        blocks == 30 ? Tone.GOLD : Tone.SILVER, 16, Motion.LINK, stage);
                if (stage == 3) {
                    Vec3 path = arrow.position().subtract(from).normalize();
                    var marks = new ArrayList<com.rabpitz.classskilltree.network.CombatPackets.Cue>(4);
                    for (int n = 10; n <= 40 && n <= distance; n += 10) {
                        Vec3 at = from.add(path.scale(n));
                        marks.add(batchCue(player, at, .4F, Motif.RANGER_GLASS_SPARK,
                                n == 40 ? Tone.GOLD : Tone.SILVER, 12, Motion.LINK, stage));
                    }
                    CombatAbilities.sendRangerBatch(player, marks);
                }
                sound(player, target.position(), SoundEvents.ARROW_HIT_PLAYER, .40F, .88F + blocks * .019F);
                player.displayClientMessage(Component.literal("Deadeye +" + Math.round(bonus) + "%" + (blocks == 30 ? " MAX" : "")), true);
            }
        }
        Active sky = CombatAbilities.rangerActive(player, 2, "ranger_skyline");
        if (sky != null) {
            float amount = shot.getFloat("damage") * (SKY_BASE[tier] + blocks * SKY_STEP[tier]);
            Vec3 center = target.position();
            CombatAbilities.queueRangerEffect(player, () -> {
                for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class,
                        AABB.ofSize(center, 6, 4, 6), SiegeClassSkills::enemy))
                    CombatAbilities.physicalHit(player, enemy, amount);
                cue(player, center, 3, Motif.SKYLINE_SQUARE, Tone.RED, 22, Motion.BURST, sky.stage);
                sound(player, center, SoundEvents.GENERIC_EXPLODE, .88F, 1F);
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void impact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof ServerPlayer player)) return;
        CompoundTag tags = arrow.getPersistentData();
        if (tags.contains(SHADOW)) {
            event.setCanceled(true);
            arrow.discard();
            if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target
                    && SiegeClassSkills.enemy(target) && SiegeSpecializations.specialization(player).equals("volley_captain")) {
                float half = tags.getFloat(SHADOW);
                CombatAbilities.queueRangerEffect(player, () -> {
                    if (CombatAbilities.physicalHit(player, target, half)) mark(player, target, player.serverLevel().getGameTime());
                });
            }
            return;
        }
    }

    private static void registerFarShot(ServerPlayer player, Active active, Vec3 origin, Vec3 velocity, float arrowDamage) {
        long now = player.serverLevel().getGameTime();
        if (velocity.lengthSqr() < .01 || active.lastShot == now) return;
        active.lastShot = now;
        if ((++active.shots & 1) == 1) {
            sound(player, origin, SoundEvents.AMETHYST_BLOCK_CHIME, .4F, 1.45F);
            return;
        }
        spawnFarArrow(player, origin, velocity, arrowDamage * FAR_DAMAGE[active.tier], active.stage);
    }

    private static SpectralArrow spawnFarArrow(ServerPlayer player, Vec3 origin, Vec3 velocity, float damage, int stage) {
        ServerLevel level = player.serverLevel();
        var arrow = new SpectralArrow(level, player);
        arrow.addTag(FAR_PROJECTILE);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setNoPhysics(true);
        arrow.setNoGravity(true);
        arrow.setPos(origin.x, origin.y, origin.z);
        arrow.shoot(velocity.x, velocity.y, velocity.z, (float) velocity.length(), 0);
        if (!level.addFreshEntity(arrow)) return null;
        var flights = FAR_FLIGHTS.computeIfAbsent(player.getUUID(), key -> new ArrayDeque<>());
        if (flights.size() >= 16) flights.removeFirst().projectile.discard();
        flights.addLast(new FarFlight(arrow, level.getGameTime() + 80, damage, stage));
        phase(player, 0, origin, yaw(velocity), .72F,
                Motif.FAR_SIGHT_BOLT, Tone.CYAN, 80, 39, Motion.LINK, arrow.getId(), stage);
        sound(player, origin, SoundEvents.CROSSBOW_SHOOT, .54F, 1.2F);
        sound(player, origin, SoundEvents.AMETHYST_BLOCK_CHIME, .71F, 1.7F);
        return arrow;
    }

    @SubscribeEvent
    public static void discardSavedFarArrow(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.loadedFromDisk() && event.getEntity().getTags().contains(FAR_PROJECTILE))
            event.setCanceled(true);
    }

    private static void tickFarFlights(ServerPlayer player) {
        var flights = FAR_FLIGHTS.get(player.getUUID());
        if (flights == null) return;
        var it = flights.iterator();
        while (it.hasNext()) {
            FarFlight flight = it.next();
            var arrow = flight.projectile;
            if (!arrow.isAlive() || arrow.level() != player.serverLevel()
                    || flight.expires <= player.serverLevel().getGameTime() || !player.isAlive()) {
                arrow.discard();
                it.remove();
                continue;
            }
            Vec3 from = flight.previous;
            Vec3 step = arrow.position().subtract(from);
            double length = step.length();
            if (length < .001) continue;
            Vec3 direction = step.scale(1 / length);
            Vec3 target = from.add(direction.scale(Math.min(length, flight.remaining)));
            Vec3 end = clip(player, from, target);
            boolean blocked = target.distanceToSqr(end) > .00001;
            double reached = from.distanceTo(end);
            if (reached > .001) {
                var targets = player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                        new AABB(from, end).inflate(.25), enemy -> enemy.isAlive() && SiegeClassSkills.enemy(enemy)
                                && !flight.hit.contains(enemy.getUUID()));
                var impacts = new ArrayList<FarImpact>(targets.size());
                for (LivingEntity enemy : targets) {
                    AABB bounds = enemy.getBoundingBox().inflate(.25);
                    Vec3 point = bounds.contains(from) ? from : bounds.clip(from, end).orElse(null);
                    if (point != null) impacts.add(new FarImpact(enemy, point, from.distanceTo(point)));
                }
                impacts.sort(Comparator.comparingDouble(FarImpact::distance));
                for (FarImpact impact : impacts) {
                    if (impact.distance > Math.min(reached, flight.remaining)) break;
                    if (flight.hit.isEmpty()) {
                        flight.remaining = Math.min(flight.remaining, impact.distance + 9);
                        arrow.setDeltaMovement(direction.scale(Math.max(1.55, arrow.getDeltaMovement().length())));
                    }
                    flight.hit.add(impact.enemy.getUUID());
                    if (CombatAbilities.physicalHit(player, impact.enemy, flight.damage)) {
                        cue(player, impact.point, .58F, Motif.RANGER_GLASS_SPARK, Tone.CYAN, 8, Motion.LINK, flight.stage);
                        sound(player, impact.point, SoundEvents.AMETHYST_BLOCK_HIT, .48F, 1.48F);
                    }
                }
            }
            if (blocked || reached >= flight.remaining - .001) {
                Vec3 stop = from.add(direction.scale(Math.min(reached, flight.remaining)));
                cue(player, stop, .52F, Motif.RANGER_GLASS_SPARK, Tone.CYAN, 11, Motion.BURST, flight.stage);
                arrow.discard();
                it.remove();
            } else {
                flight.remaining -= reached;
                flight.previous = end;
                if (flight.hit.isEmpty()) arrow.setDeltaMovement(arrow.getDeltaMovement().add(0, -.05, 0));
            }
        }
        if (flights.isEmpty()) FAR_FLIGHTS.remove(player.getUUID());
    }

    private record FarImpact(LivingEntity enemy, Vec3 point, double distance) {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel) || !SiegeClassSkills.enemy(target)
                || target.getTags().contains("rpve_no_soul") || target.getPersistentData().getBoolean(CLAIMED)) return;
        LivingEntity owner = event.getSource().getEntity() instanceof LivingEntity entity ? entity : target.getKillCredit();
        if (!(owner instanceof ServerPlayer player) || !SiegeSpecializations.specialization(player).equals("soul_duelist")) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer)
                && target.tickCount - target.getLastHurtByMobTimestamp() > 100) return;
        target.getPersistentData().putBoolean(CLAIMED, true);
        int gain = target.getUUID().equals(reapTarget) ? 2 : 1;
        setSouls(player, Math.min(Long.MAX_VALUE - gain, souls(player)) + gain);
        flushHarvest(player);
        var window = HARVEST.computeIfAbsent(player.getUUID(), key -> new HarvestWindow(player, player.serverLevel().getGameTime() + 10));
        window.total += gain;
        window.lastOrigin = target.position().add(0, .6, 0);
        if (window.individual < 8) {
            window.individual++;
            trail(player, window.lastOrigin, player.position().add(0, 1.3, 0), Motif.SOUL_WISP, Tone.CYAN, 10,
                    SiegeSpecializations.paidLevels(player, 0));
        } else {
            window.overflow += gain;
        }
    }

    private static void flushHarvest(ServerPlayer player) {
        var window = HARVEST.get(player.getUUID());
        if (window == null) return;
        if (window.level != player.serverLevel() || !player.isAlive()) {
            HARVEST.remove(player.getUUID());
            return;
        }
        if (player.serverLevel().getGameTime() < window.close) return;
        HARVEST.remove(player.getUUID());
        if (window.overflow > 0)
            trail(player, window.lastOrigin, player.position().add(0, 1.3, 0), Motif.SOUL_WISP, Tone.CYAN, 10,
                    SiegeSpecializations.paidLevels(player, 0));
        sound(player, player.position(), SoundEvents.AMETHYST_BLOCK_CHIME, .44F, 1.25F);
        player.displayClientMessage(Component.literal("Soul Harvest +" + window.total + " | " + souls(player) + " souls"), true);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) applyAttack(player);
    }

    static void specializationChanged(ServerPlayer player, String previous, String next) {
        if (previous.equals("soul_duelist") && !next.equals("soul_duelist")) setSouls(player, 0);
        else if (next.equals("soul_duelist")) applyAttack(player);
    }

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        ServerPlayer player = TreeDamageAudit.controlledAttacker(level, "a4189442-a414-4fe4-b478-cc9410660395", "RangerDuelAudit");
        LivingEntity enemy = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        if (enemy == null) return 0;
        CompoundTag saved = persistent(player);
        CompoundTag progression = new CompoundTag();
        saved.put("ClassProgression", progression);
        long now = level.getGameTime();
        try {
            progression.putString("specialization", "sharpshooter");
            Arrow shot = new Arrow(level, player);
            CompoundTag origin = new CompoundTag();
            origin.putFloat("damage", 10);
            shot.getPersistentData().put(RELEASE, origin);
            com.rabpitz.classskilltree.network.CombatPackets.auditCueRoundTrip();
            String[] tiers = {"B", "A", "S", "SS"};
            double[] ranges = {9,10,20,40,41};
            float[][] expected = {{10,10,30,70,70},{10,10,32,76,76},{10,10,34,82,82},{10,10,40,100,100}};
            for (int i = 0; i < tiers.length; i++) {
                progression.putString("chosen_" + tiers[i], "audit");
                for (int j=0; j<ranges.length; j++) {
                    shot.setPos(ranges[j], 0, 0);
                    var event = new LivingDamageEvent(enemy, level.damageSources().arrow(shot, player), 10);
                    damage(event);
                    if (Math.abs(event.getAmount() - expected[i][j]) > .001F)
                        throw new IllegalStateException("Deadeye tier " + i + " range " + ranges[j] + " got " + event.getAmount());
                }
            }
            progression.putString("specialization", "volley_captain");
            damage(new LivingDamageEvent(enemy, level.damageSources().arrow(shot, player), 10));
            var pending = new LivingDamageEvent(enemy, level.damageSources().magic(), 10);
            damage(pending);
            if (pending.getAmount() != 10 || vulnerable(enemy, now) || !vulnerable(enemy, now + 1)
                    || vulnerable(enemy, now + 61)) throw new IllegalStateException("Volley Mark window");
            enemy.getPersistentData().putLong(MARK_START, now);
            var marked = new LivingDamageEvent(enemy, level.damageSources().magic(), 10);
            damage(marked);
            if (marked.getAmount() != 20) throw new IllegalStateException("Vulnerable did not amplify external damage");
            progression.putString("specialization", "soul_duelist");
            setSouls(player, 1_001);
            if (souls(player) != 1_001) throw new IllegalStateException("Soul balance capped");
            double attack = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            var kit = com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("soul_duelist");
            var slash = prepare(player, kit.get(0), 0, 0, now);
            if (slash == null || souls(player) != 996 || Math.abs(slash.attack - attack) > .001
                    || Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - (attack - .5)) > .001)
                throw new IllegalStateException("Slash did not snapshot before spending");
            finish(player, slash, now + 4);
            if (souls(player) != 1_001) throw new IllegalStateException("Interrupted windup did not refund souls");
            var released = prepare(player, kit.get(0), 0, 0, now);
            released.released = true;
            finish(player, released, now + 12);
            if (souls(player) != 996) throw new IllegalStateException("Released cast was refunded");
            setSouls(player, 51);
            CombatAbilities.rangerSetReady(player, "soul_duelist", 0, now + 100);
            CombatAbilities.rangerSetReady(player, "soul_duelist", 1, now + 150);
            var feast = prepare(player, kit.get(2), 2, 0, now);
            if (feast == null || souls(player) != 26) throw new IllegalStateException("Feast floor cost");
            start(player, feast, now);
            if (CombatAbilities.rangerReadyAt(player, "soul_duelist", 0, now) != now + 20)
                throw new IllegalStateException("Feast start timer");
            feast.used[0] = true;
            finish(player, feast, now + 70);
            if (CombatAbilities.rangerReadyAt(player, "soul_duelist", 0, now + 70) != now + 370
                    || CombatAbilities.rangerReadyAt(player, "soul_duelist", 1, now + 70) != now + 150)
                throw new IllegalStateException("Feast exit timer");
            auditHorizonFlight(level, player);
            progression.putString("specialization", "sharpshooter");
            auditFarFlight(level, player);
            source.sendSuccess(() -> Component.literal("Ranger and Soul Eater audit passed: 20 Deadeye checks, delayed Vulnerable, uncapped souls, pre-cost snapshot, refund boundaries, Feast timers, 25 visual packet variants, Horizon piercing, and Far Sight release, multishot gating, damage, and wall collision."), false);
            return 1;
        } catch (RuntimeException error) {
            source.sendFailure(Component.literal("Ranger and Soul Eater audit failed: " + error.getMessage()));
            return 0;
        } finally {
            setSouls(player, 0);
            saved.remove("ClassProgression");
            enemy.discard();
        }
    }

    private static void auditFarFlight(ServerLevel level, ServerPlayer player) {
        BlockPos spawn = level.getSharedSpawnPos();
        Vec3 start = new Vec3(spawn.getX() + .5, level.getMaxBuildHeight() - 12.5, spawn.getZ() + .5);
        BlockPos wall = BlockPos.containing(start.add(0, 0, 8));
        var wallState = level.getBlockState(wall);
        var lowerWallState = level.getBlockState(wall.below());
        var targets = new ArrayList<LivingEntity>();
        try {
            for (int distance : new int[]{3, 6, 10}) {
                var enemy = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
                if (enemy == null) throw new IllegalStateException("Cannot create Far Sight target");
                enemy.setNoAi(true);
                enemy.setNoGravity(true);
                enemy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
                enemy.setHealth(100);
                enemy.setPos(start.x, start.y - 1, start.z + distance);
                if (!level.addFreshEntity(enemy)) throw new IllegalStateException("Cannot add Far Sight target");
                targets.add(enemy);
            }
            level.setBlockAndUpdate(wall, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(wall.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            var skill = com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("sharpshooter").get(1);
            var active = prepare(player, skill, 1, 0, level.getGameTime());
            Vec3 velocity = new Vec3(0, 0, 2.3);
            registerFarShot(player, active, start, velocity, 7);
            registerFarShot(player, active, start, velocity, 7);
            if (active.shots != 1 || FAR_FLIGHTS.containsKey(player.getUUID()))
                throw new IllegalStateException("Far Sight counted multishot or fired on shot one");
            active.lastShot--;
            registerFarShot(player, active, start, velocity, 7);
            var flights = FAR_FLIGHTS.get(player.getUUID());
            if (flights == null || flights.size() != 1)
                throw new IllegalStateException("Far Sight did not spawn one projectile on shot two");
            var arrow = flights.getFirst().projectile;
            if (arrow.getPersistentData().contains(RELEASE) || !SkillTreeEvents.isGeneratedArcherArrow(arrow))
                throw new IllegalStateException("Far Sight was counted as a real shot");
            arrow.tick();
            tickFarFlights(player);
            if (arrow.getZ() <= start.z + 1)
                throw new IllegalStateException("Far Sight projectile did not fly forward");
            for (int tick = 0; tick < 10 && arrow.isAlive(); tick++) {
                arrow.tick();
                tickFarFlights(player);
            }
            float damage = 7 * FAR_DAMAGE[active.tier];
            for (int i = 0; i < 2; i++) {
                float dealt = 100 - targets.get(i).getHealth();
                if (dealt < damage * .7F || dealt > damage + .01F)
                    throw new IllegalStateException("Far Sight missed or hit target twice: " + dealt);
            }
            if (arrow.isAlive() || targets.get(2).getHealth() < 100)
                throw new IllegalStateException("Far Sight passed through solid terrain");
        } finally {
            cancelFlights(player);
            level.setBlockAndUpdate(wall, wallState);
            level.setBlockAndUpdate(wall.below(), lowerWallState);
            for (LivingEntity target : targets) target.discard();
        }
    }

    private static void auditHorizonFlight(ServerLevel level, ServerPlayer player) {
        BlockPos spawn = level.getSharedSpawnPos();
        Vec3 start = new Vec3(spawn.getX() + .5, level.getMaxBuildHeight() - 12, spawn.getZ() + .5);
        Vec3[] placement = {start.add(0, -1, 2.5), start.add(0, -1, 5.5), start.add(2, -1, 5.5)};
        var targets = new ArrayList<LivingEntity>();
        try {
            for (Vec3 at : placement) {
                var mob = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
                if (mob == null) throw new IllegalStateException("Cannot create Horizon target");
                mob.setNoAi(true);
                mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
                mob.setHealth(100);
                mob.setPos(at.x, at.y, at.z);
                if (!level.addFreshEntity(mob)) throw new IllegalStateException("Cannot add Horizon target");
                targets.add(mob);
            }
            var flights = new ArrayDeque<BoltFlight>();
            flights.add(new BoltFlight(level, start, start.add(0, 0, 8), 20, 0));
            FLIGHTS.put(player.getUUID(), flights);
            for (int i = 0; i < 4; i++) tickFlights(player);
            if (FLIGHTS.containsKey(player.getUUID()))
                throw new IllegalStateException("Horizon projectile survived past its endpoint");
            for (LivingEntity victim : targets)
                if (victim.getHealth() >= 100 || victim.getHealth() <= 65)
                    throw new IllegalStateException("Horizon pierce/splash did not hit exactly once: " + victim.getHealth());
        } finally {
            cancelFlights(player);
            targets.forEach(LivingEntity::discard);
        }
    }

    private static void mark(ServerPlayer player, LivingEntity target, long now) {
        boolean already = vulnerable(target, now);
        CompoundTag data = target.getPersistentData();
        data.putLong(MARK_START, already ? now : now + 1);
        data.putLong(MARK, now + 61);
        long shown = data.getLong("CST_VulnerableCueAt");
        if (!already || now - shown >= 8) {
            int id = !already ? 0 : data.getInt("CST_VulnerableCue");
            data.putInt("CST_VulnerableCue", phase(player, id, target.position(), 0, .9F, Motif.VULNERABLE_SEAL,
                    Tone.GOLD, 60, 0, Motion.LINK, target.getId(), SiegeSpecializations.paidLevels(player, 0)));
            data.putLong("CST_VulnerableCueAt", now);
        }
    }

    private static boolean vulnerable(LivingEntity target, long now) {
        CompoundTag data = target.getPersistentData();
        return data.getLong(MARK) > now && data.getLong(MARK_START) <= now;
    }

    private static CompoundTag persistent(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    static long souls(ServerPlayer player) { return persistent(player).getLong(SOUL); }

    private static void setSouls(ServerPlayer player, long amount) {
        persistent(player).putLong(SOUL, amount);
        applyAttack(player);
        CombatAbilities.rangerHudChanged(player);
    }

    private static void applyAttack(ServerPlayer player) {
        var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack == null) return;
        attack.removeModifier(SOUL_ATTACK);
        if (souls(player) > 0 && SiegeSpecializations.specialization(player).equals("soul_duelist"))
            attack.addTransientModifier(new AttributeModifier(SOUL_ATTACK, "Soul Harvest", souls(player) * .1,
                    AttributeModifier.Operation.ADDITION));
    }

    private static float cachedArrow(ServerPlayer player) {
        return Math.max(6, persistent(player).getFloat("CST_LastArrowDamage"));
    }

    private static void update(ServerPlayer player, Target lock) {
        if (player.serverLevel().getEntity(lock.id) instanceof LivingEntity target && target.isAlive())
            lock.position = target.position();
    }

    private static List<LivingEntity> enemies(ServerPlayer player, Vec3 center, double radius) {
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                entity -> SiegeClassSkills.enemy(entity) && entity.distanceToSqr(center) <= radius * radius);
    }

    private static List<LivingEntity> lane(ServerPlayer player, Vec3 from, Vec3 to, double width, double height) {
        var list = player.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(width, height, width),
                entity -> SiegeClassSkills.enemy(entity) && entity.getBoundingBox().inflate(width, height, width).clip(from, to).isPresent());
        var sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(from)));
        return sorted;
    }

    private static Vec3 clip(ServerPlayer player, Vec3 from, Vec3 to) {
        return player.serverLevel().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
    }

    private static void trail(ServerPlayer player, Vec3 from, Vec3 to, Motif motif, Tone tone, int ticks, int stage) {
        CombatAbilities.rangerTrail(player, from, to, motif, tone, ticks, stage);
    }

    private static void cue(ServerPlayer player, Vec3 pos, float radius, Motif motif, Tone tone, int duration, Motion motion, int stage) {
        phase(player, 0, pos, player.getYRot(), radius, motif, tone, duration, 0, motion, 0, stage);
    }

    private static int phase(ServerPlayer player, int id, Vec3 point, float yaw, float radius, Motif motif,
                             Tone tone, int duration, int phase, Motion motion, int follow, int stage) {
        return CombatAbilities.sendRangerPhase(player, id, point, yaw, radius, motif, tone, duration, phase, motion, follow, stage);
    }

    private static com.rabpitz.classskilltree.network.CombatPackets.Cue batchCue(
            ServerPlayer player, Vec3 point, float radius, Motif motif, Tone tone, int ticks, Motion motion, int stage) {
        return CombatAbilities.rangerCue(player, 0, point, player.getYRot(), radius, motif, tone, ticks, 0, motion, 0, stage, 0);
    }

    private static float yaw(Vec3 direction) {
        return (float) Math.atan2(-direction.x, direction.z) * Mth.RAD_TO_DEG;
    }

    private static void sound(ServerPlayer player, Vec3 point, SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, BlockPos.containing(point), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
