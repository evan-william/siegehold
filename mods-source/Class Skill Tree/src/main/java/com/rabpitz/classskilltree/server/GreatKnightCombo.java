package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

final class GreatKnightCombo {
    static final String PROGRAM = "warrior_royal_dive";
    static final int STUN_TICKS = 100;
    private static final int[] STRIKE_TICKS = {13, 24, 36, 51};
    private static final String[] DAMAGE_PARTS = {"first", "second", "third", "main"};
    private static final Motif[] ARCS = {Motif.HOLY_ARC, Motif.LUNAR_CUT, Motif.SIEGE_BLADE, Motif.CROWN_SWORD};
    private static final Tone[] COLORS = {Tone.GOLD, Tone.CYAN, Tone.GOLD, Tone.GOLD};

    private final Vec3 start;
    private final Vec3 forward;
    private final Vec3 side;
    private final int poseId;
    private Vec3 trailStart;

    GreatKnightCombo(ServerPlayer player, WarriorRework.Cast cast) {
        start = player.position();
        Vec3 heading = cast.point.subtract(start).multiply(1, 0, 1).normalize();
        forward = heading.lengthSqr() > 0 ? heading : WarriorRework.forward(cast.yaw);
        side = new Vec3(forward.z, 0, -forward.x);
        trailStart = start.add(0, .75, 0);
        poseId = pose(player, cast, CombatPackets.KNIGHT_COMBO_POSE, 60);
        WarriorRework.sound(player, start, SoundEvents.ARMOR_EQUIP_IRON, .9F, .78F);
    }

    void finish(ServerPlayer player, WarriorRework.Cast cast, ServerLevel level) {
        if (cast.elapsed < 60)
            CombatAbilities.cancelRedesignCue(player, level, poseId, cast.point, Motif.CROWN_SWORD, cast.upgrade);
    }

    boolean tick(ServerPlayer player, WarriorRework.Cast cast, LivingEntity enemy, int tick) {
        if (enemy == null) return false;
        if (tick < 5 || tick > STRIKE_TICKS[3]) return true;
        Vec3 ground = enemy.position();
        double clearance = Math.max(1.25, enemy.getBbWidth() * .5 + .8);
        Vec3 approach = ground.subtract(forward.scale(clearance));
        Vec3 flank = ground.add(side.scale(clearance + .45)).add(0, 1.25, 0);
        Vec3 upper = ground.subtract(side.scale(clearance + .55)).add(0, 3.1, 0);
        Vec3 apex = approach.add(0, 4.8, 0);
        Vec3 desired;
        if (tick <= 13) desired = start.lerp(approach, blend(tick, 5, 13));
        else if (tick <= 24) desired = approach.lerp(flank, blend(tick, 13, 24));
        else if (tick <= 36) {
            double t = blend(tick, 24, 36);
            desired = flank.lerp(upper, t).add(forward.scale(-Math.sin(t * Math.PI) * clearance));
        } else if (tick <= 45) desired = upper.lerp(apex, blend(tick, 36, 45));
        else desired = apex.lerp(approach, Math.pow(blend(tick, 45, 51), 1.5));
        advance(player, desired);

        if (tick % 3 == 0 || tick == STRIKE_TICKS[3]) {
            Vec3 next = player.position().add(0, .75, 0);
            CombatAbilities.rangerTrail(player, trailStart, next, Motif.DASH_TRAIL,
                    tick > 36 ? Tone.GOLD : Tone.CYAN, 8 + cast.upgrade, cast.upgrade, CombatPackets.KNIGHT_COMBO_TRAIL);
            trailStart = next;
        }
        if (tick == 45) {
            WarriorRework.sound(player, player.position(), SoundEvents.TRIDENT_THROW, 1F, .72F);
            WarriorRework.cue(player, player.position().add(side.scale(1.7)), cast.yaw, 4 + cast.upgrade,
                    Motif.CROWN_SWORD, Tone.GOLD, 10, Motion.FORM, cast.upgrade);
        }
        for (int i = 0; i < STRIKE_TICKS.length; i++) {
            if (tick == STRIKE_TICKS[i]) strike(player, cast, enemy, i);
        }
        return true;
    }

    private static void strike(ServerPlayer player, WarriorRework.Cast cast, LivingEntity enemy, int index) {
        if (player.distanceToSqr(enemy) > Math.pow(4.5 + enemy.getBbWidth() * .5, 2)
                || !player.hasLineOfSight(enemy)) return;
        boolean finalStrike = index == STRIKE_TICKS.length - 1;
        Vec3 at = finalStrike ? enemy.position() : enemy.position().add(0, Math.min(1.35, enemy.getBbHeight() * .5), 0);
        float facing = WarriorRework.yaw(enemy.position().subtract(player.position()));
        WarriorRework.impact(player, at, facing + (index == 1 ? 55 : index == 2 ? -50 : 0),
                cast.reach(finalStrike ? 5.5F : 3.6F + index * .5F), ARCS[index], COLORS[index],
                finalStrike ? Motion.FALL : Motion.SLASH, cast.upgrade,
                finalStrike ? SoundEvents.GENERIC_EXPLODE : SoundEvents.PLAYER_ATTACK_SWEEP, ParticleTypes.CRIT);
        if (finalStrike) {
            WarriorRework.cue(player, at, facing, cast.reach(5), Motif.CRUSHER_RING, Tone.GOLD,
                    18, Motion.BURST, cast.upgrade);
            WarriorRework.sound(player, at, SoundEvents.ANVIL_LAND, .9F, .77F);
        }
        CombatAbilities.physicalHit(player, enemy, cast.damage(DAMAGE_PARTS[index]));
        if (finalStrike && enemy.isAlive()) WarriorRework.stun(enemy, STUN_TICKS);
    }

    private static void advance(ServerPlayer player, Vec3 desired) {
        Vec3 from = player.position();
        Vec3 delta = desired.subtract(from);
        double distance = delta.length();
        if (distance < .025) return;
        int steps = Mth.ceil(Math.min(distance, 2.4) / .30);
        Vec3 step = delta.scale(Math.min(distance, 2.4) / (distance * steps));
        Vec3 next = from;
        for (int i = 1; i <= steps; i++) {
            Vec3 candidate = from.add(step.scale(i));
            if (!CombatAbilities.canMove(player, candidate)) break;
            next = candidate;
        }
        if (next != from && CombatAbilities.move(player, next)) player.setDeltaMovement(Vec3.ZERO);
    }

    private static double blend(int tick, int from, int to) {
        double time = Mth.clamp((tick - from) / (double) (to - from), 0, 1);
        return time * time * (3 - 2 * time);
    }

    static int pose(ServerPlayer player, WarriorRework.Cast cast, int phase, int duration) {
        return CombatAbilities.sendRangerPhase(player, 0, player.position(), cast.yaw, 1,
                Motif.CROWN_SWORD, Tone.GOLD, duration, phase, Motion.FORM, player.getId(), cast.upgrade);
    }
}
