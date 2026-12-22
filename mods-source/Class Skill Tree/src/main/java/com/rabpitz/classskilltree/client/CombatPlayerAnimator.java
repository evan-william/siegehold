package com.rabpitz.classskilltree.client;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

final class CombatPlayerAnimator implements IAnimation {
    private static final Set<AbstractClientPlayer> INSTALLED = Collections.newSetFromMap(new WeakHashMap<>());
    private final AbstractClientPlayer player;

    private CombatPlayerAnimator(AbstractClientPlayer player) { this.player = player; }

    static void attach(AbstractClientPlayer player) {
        if (INSTALLED.add(player))
            PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(1200, new CombatPlayerAnimator(player));
    }

    @Override
    public boolean isActive() { return CombatPlayerPose.get(player) != null; }

    @Override
    public void setupAnim(float partialTick) { }

    @Override
    public Vec3f get3DTransform(String bone, TransformType type, float partial, Vec3f base) {
        var pose = CombatPlayerPose.get(player);
        if (pose == null || type != TransformType.ROTATION) return base;
        boolean left = player.getMainArm() == HumanoidArm.LEFT;
        String track = left ? switch (bone) {
            case "rightArm" -> "leftArm";
            case "leftArm" -> "rightArm";
            case "rightLeg" -> "leftLeg";
            case "leftLeg" -> "rightLeg";
            default -> bone;
        } : bone;
        if (!pose.tracks().containsKey(track) && !pose.entry().containsKey(track)) return base;
        float elapsed=player.level().getGameTime()-pose.start()+partial;
        float flip = left ? -Mth.DEG_TO_RAD : Mth.DEG_TO_RAD;
        return base.add(new Vec3f(pose.rotation(track,1,elapsed) * Mth.DEG_TO_RAD,
                pose.rotation(track,2,elapsed) * flip, pose.rotation(track,3,elapsed) * flip));
    }
}
