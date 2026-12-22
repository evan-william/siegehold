package com.rabpitz.classskilltree.server.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

final class RebelMirrorEvents {
    private RebelMirrorEvents() {
    }

    static void attackMirror(MirrorSelfEntity rebel, LivingEntity target) {
        rebel.attackMirror(target);
    }

    static void tickCopiedSkillStates(MirrorSelfEntity rebel, ServerPlayer owner, LivingEntity target) {
        rebel.tickCopiedSkillStates(owner, target);
    }

    static void castRandomCopiedSkill(MirrorSelfEntity rebel, ServerPlayer owner, LivingEntity target) {
        rebel.castRandomCopiedSkill(owner, target);
    }
}
