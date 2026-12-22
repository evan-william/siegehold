package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.data.SkillEvolution.Style;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;

final class EvolutionEffects {
    record Pending(Style style, ServerLevel level, Vec3 point, float yaw, float radius, float power,
                   Tone tone, int evolution, long due) {}

    private EvolutionEffects() {}

    static void preview(Pending pulse) {
        Motion motion = pulse.style() == Style.METEOR || pulse.style() == Style.SKY ? Motion.FALL : Motion.FORM;
        CombatAbilities.evolutionCue(pulse.level(), pulse.point(), pulse.yaw(), pulse.radius(),
                motif(pulse.style()), pulse.tone(), 12, motion, pulse.evolution());
    }

    static void release(ServerPlayer player, Pending pulse) {
        if (player.serverLevel() != pulse.level() || !pulse.level().hasChunkAt(BlockPos.containing(pulse.point()))) return;
        Style style = pulse.style();
        var hit = new ArrayList<LivingEntity>(10);
        boolean aid = style == Style.GUARD || style == Style.SANCTIFY;
        Vec3 front = Vec3.directionFromRotation(0, pulse.yaw());
        double radiusSq = pulse.radius() * pulse.radius();
        var type = EntityTypeTest.<Entity, LivingEntity>forClass(LivingEntity.class);
        pulse.level().getEntities(type, new AABB(pulse.point(), pulse.point()).inflate(pulse.radius(), 3.5, pulse.radius()),
                target -> target.isAlive() && target.position().subtract(pulse.point()).horizontalDistanceSqr() <= radiusSq
                        && (aid ? target == player || SiegeClassSkills.allied(player, target)
                                : SiegeClassSkills.enemy(target) && inPattern(style, pulse, front, target.position())),
                hit, 5 + pulse.evolution());
        int duration = 25 + 10 * pulse.evolution();
        float drain = 0;
        for (LivingEntity target : hit) {
            if (aid) {
                if (style == Style.SANCTIFY) target.heal(Math.min(10, pulse.power() * .44F));
                target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, duration, 0));
                continue;
            }
            switch (style) {
                case FIRE, METEOR -> target.setSecondsOnFire(2 + pulse.evolution());
                case ICE -> {
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), 80 + duration));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1));
                }
                case BREAK -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0));
                case SNARE -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 2));
                case VENOM -> target.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0));
                case SHOCK -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 16, 2));
                case DREAD -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, duration, 0));
                case GALE, DRAG -> {
                    if (SiegeClassSkills.lightMob(target)) {
                        Vec3 dir = target.position().subtract(pulse.point()).multiply(1, 0, 1).normalize();
                        double force = style == Style.DRAG ? -.62 : .80;
                        target.push(dir.x * force, .13, dir.z * force);
                    }
                }
                default -> {}
            }
            if (CombatAbilities.hit(player, target, pulse.power()) && style == Style.DRAIN) drain += pulse.power() * .13F;
        }
        if (drain > 0) player.heal(Math.min(10, drain));
        CombatAbilities.evolutionCue(pulse.level(), pulse.point(), pulse.yaw(), pulse.radius(),
                motif(style), pulse.tone(), 18, impact(style), pulse.evolution());
        var sound = style == Style.METEOR || style == Style.BREAK ? SoundEvents.GENERIC_EXPLODE
                : style == Style.SHOCK ? SoundEvents.TRIDENT_THUNDER : SoundEvents.AMETHYST_BLOCK_CHIME;
        pulse.level().playSound(null, BlockPos.containing(pulse.point()), sound, SoundSource.PLAYERS, .77F, .88F);
    }

    private static boolean inPattern(Style style, Pending pulse, Vec3 front, Vec3 point) {
        Vec3 offset = point.subtract(pulse.point());
        double along = offset.dot(front);
        double cross = Math.abs(offset.x * front.z - offset.z * front.x);
        return switch (style) {
            case BOLT -> along >= 0 && cross <= 1.6 + .35 * pulse.evolution();
            case CROSS -> cross <= 2 || Math.abs(along) <= 2;
            case SLASH -> along >= -.5 && cross <= Math.max(2, .85 * along + 1.5);
            default -> true;
        };
    }

    private static Motif motif(Style style) {
        return switch (style) {
            case SANCTIFY -> Motif.LANTERNS;
            case SKY -> Motif.SWORD_RAIN;
            case SLASH -> Motif.CRESCENT;
            case DRAG -> Motif.CHAINS;
            case DREAD -> Motif.BROKEN_CLOCK;
            case BREAK -> Motif.FAULTS;
            case GUARD -> Motif.PLATES;
            case CROSS -> Motif.SLITS;
            case GALE -> Motif.VORTEX;
            case DRAIN -> Motif.VEINS;
            case BOLT -> Motif.RAIL;
            case SNARE -> Motif.ROOTS;
            case SHOCK -> Motif.SWITCH_NODES;
            case FIRE -> Motif.CINDERS;
            case METEOR -> Motif.SOLAR_METEOR;
            case ICE -> Motif.GLACIER;
            case VENOM -> Motif.GLASSHOUSE;
        };
    }

    private static Motion impact(Style style) {
        return switch (style) {
            case BOLT, SHOCK -> Motion.BOLT;
            case DRAG -> Motion.PULL;
            case SLASH, CROSS -> Motion.SLASH;
            case SKY -> Motion.FALL;
            case BREAK, METEOR -> Motion.BURST;
            case GUARD, SANCTIFY -> Motion.ASCEND;
            case ICE, SNARE -> Motion.RISE;
            case GALE -> Motion.FAN;
            default -> Motion.WAVE;
        };
    }
}
