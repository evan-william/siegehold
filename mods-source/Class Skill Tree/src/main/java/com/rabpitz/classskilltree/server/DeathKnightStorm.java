package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.UUID;

final class DeathKnightStorm {
    private static final int COMBO_HITS = 5;
    private static final float MARK_CHANCE = .20F;
    private final int evolution;
    private final ArrayDeque<Slash> swings = new ArrayDeque<>();
    private int combo;
    private long nextSwing;
    private long diveStart = Long.MIN_VALUE;

    DeathKnightStorm(int evolution) {
        this.evolution = evolution;
    }

    int combo() { return combo; }
    boolean hasPending() { return !swings.isEmpty(); }

    boolean swing(ServerPlayer player, LivingEntity primary, long now, float damage) {
        if (now < nextSwing || swings.size() >= 4) return false;
        nextSwing = now + 1;
        combo = (combo + 1) % COMBO_HITS;
        boolean dive = combo == 0;
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        if (dive) {
            diveStart = now;
            if (player.serverLevel().noCollision(player, player.getBoundingBox().move(0, .82, 0))) {
                player.setDeltaMovement(0, .86, 0);
                player.hurtMarked = true;
            }
        }
        float reach = (dive ? 9.0F : 6.0F) + evolution * 1.6F;
        var slash = new Slash(origin, yaw, primary.getUUID(), now + (dive ? 9 : 1), reach,
                damage * (dive ? 1.85F : 1F), dive);
        swings.add(slash);
        CombatAbilities.evolutionCue(player.serverLevel(), origin, yaw, reach,
                dive ? Motif.DREAD_DIVE : Motif.DREAD_ARC, Tone.VIOLET, dive ? 13 : 9,
                dive ? Motion.DOOM_DIVE : Motion.DOOM_SLASH, evolution, player.getId());
        return true;
    }

    void tick(ServerPlayer player, long now) {
        if (diveStart != Long.MIN_VALUE) {
            long age = now - diveStart;
            if (age <= 14) player.fallDistance = 0;
            if (age == 5 && !player.onGround()) {
                player.setDeltaMovement(player.getDeltaMovement().multiply(.45, 0, .45).add(0, -1.18, 0));
                player.hurtMarked = true;
            }
        }
        // Death dives may finish after a normal slash entered the queue.
        for (var it = swings.iterator(); it.hasNext();) {
            var slash = it.next();
            if (now < slash.due()) continue;
            it.remove();
            resolve(player, slash);
        }
    }

    private void resolve(ServerPlayer player, Slash slash) {
        var level = player.serverLevel();
        if (!level.hasChunkAt(BlockPos.containing(slash.origin()))) return;
        Vec3 direction = Vec3.directionFromRotation(0, slash.yaw());
        var targets = new ArrayList<LivingEntity>(10);
        var type = EntityTypeTest.<Entity, LivingEntity>forClass(LivingEntity.class);
        double rangeSq = slash.reach() * slash.reach();
        level.getEntities(type, new AABB(slash.origin(), slash.origin()).inflate(slash.reach(), 3, slash.reach()),
                target -> {
                    if (!target.isAlive() || !SiegeClassSkills.enemy(target)) return false;
                    Vec3 delta = target.position().subtract(slash.origin());
                    if (delta.horizontalDistanceSqr() > rangeSq) return false;
                    double along = delta.dot(direction);
                    double across = Math.abs(delta.x * direction.z - delta.z * direction.x);
                    return along >= (slash.dive() ? -1 : -.5) && across <= 1.9 + along * .82;
                }, targets, 6 + evolution);
        // The primary hit already received its bonus in the original damage event.
        for (LivingEntity target : targets) {
            boolean primary = slash.primary().equals(target.getUUID());
            if ((primary || CombatAbilities.hit(player, target, slash.damage()))
                    && player.getRandom().nextFloat() < MARK_CHANCE) SiegeSpecializations.applyAbilityMark(player, target);
        }
        level.playSound(null, BlockPos.containing(slash.origin()),
                slash.dive() ? SoundEvents.ENDER_DRAGON_GROWL : SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, slash.dive() ? .86F : .60F, slash.dive() ? 1.06F : .82F);
    }

    private record Slash(Vec3 origin, float yaw, UUID primary, long due, float reach, float damage, boolean dive) {}
}
