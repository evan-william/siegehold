package com.rabpitz.classskilltree.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;

final class SilkEchoRenderer {
    private PlayerModel<AbstractClientPlayer> regular;
    private PlayerModel<AbstractClientPlayer> slim;
    private final CombatPlayerPose.Pose[] clips = new CombatPlayerPose.Pose[4];

    void draw(AbstractClientPlayer source, PoseStack stack, MultiBufferSource buffers,
              float progress, int alpha, int evolution) {
        boolean narrow = "slim".equals(source.getModelName());
        PlayerModel<AbstractClientPlayer> model = model(narrow);
        if (clips[evolution] == null) clips[evolution] = CombatPlayerPose.silkEcho(evolution);
        var clip = clips[evolution];
        boolean left = source.getMainArm() == HumanoidArm.LEFT;
        apply(model.head, clip, "head", progress, left);
        apply(model.body, clip, "body", progress, left);
        apply(model.rightArm, clip, left ? "leftArm" : "rightArm", progress, left);
        apply(model.leftArm, clip, left ? "rightArm" : "leftArm", progress, left);
        apply(model.rightLeg, clip, left ? "leftLeg" : "rightLeg", progress, left);
        apply(model.leftLeg, clip, left ? "rightLeg" : "leftLeg", progress, left);
        model.hat.copyFrom(model.head);
        model.jacket.copyFrom(model.body);
        model.leftSleeve.copyFrom(model.leftArm);
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftPants.copyFrom(model.leftLeg);
        model.rightPants.copyFrom(model.rightLeg);
        model.hat.visible = source.isModelPartShown(PlayerModelPart.HAT);
        model.jacket.visible = source.isModelPartShown(PlayerModelPart.JACKET);
        model.leftSleeve.visible = source.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        model.rightSleeve.visible = source.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        model.leftPants.visible = source.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        model.rightPants.visible = source.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        float sweep = Mth.clamp((progress - .12F) / .66F, 0, 1);
        float turn = sweep * sweep * (3F - 2F * sweep);
        stack.mulPose(Axis.YP.rotationDegrees(turn * (left ? -270F : 270F)));
        stack.scale(-1F, -1F, 1F);
        stack.translate(0, -1.501, 0);
        model.renderToBuffer(stack, buffers.getBuffer(RenderType.entityTranslucent(source.getSkinTextureLocation())),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1F, .83F, .94F,
                Math.min(.72F, alpha / 255F));
    }

    private PlayerModel<AbstractClientPlayer> model(boolean narrow) {
        var layers = Minecraft.getInstance().getEntityModels();
        if (narrow) {
            if (slim == null) slim = new PlayerModel<>(layers.bakeLayer(ModelLayers.PLAYER_SLIM), true);
            return slim;
        }
        if (regular == null) regular = new PlayerModel<>(layers.bakeLayer(ModelLayers.PLAYER), false);
        return regular;
    }

    private static void apply(ModelPart part, CombatPlayerPose.Pose clip, String bone, float progress, boolean left) {
        part.resetPose();
        float[][] frames = clip.tracks().get(bone);
        if (frames == null) return;
        float mirror = left ? -Mth.DEG_TO_RAD : Mth.DEG_TO_RAD;
        part.xRot += clip.sample(frames, 1, progress) * Mth.DEG_TO_RAD;
        part.yRot += clip.sample(frames, 2, progress) * mirror;
        part.zRot += clip.sample(frames, 3, progress) * mirror;
    }
}
