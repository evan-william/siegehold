package com.rabpitz.classskilltree.server.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

final class MirrorSkillEvents {
    private MirrorSkillEvents() {
    }

    static void attackMirror(MirrorSelfEntity mirror, LivingEntity target) {
        mirror.attackMirror(target);
    }

    static void tickCopiedSkillStates(MirrorSelfEntity mirror, ServerPlayer owner, LivingEntity target) {
        mirror.tickCopiedSkillStates(owner, target);
    }

    static void castRandomCopiedSkill(MirrorSelfEntity mirror, ServerPlayer owner, LivingEntity target) {
        mirror.castRandomCopiedSkill(owner, target);
    }
}
