package com.rabpitz.classskilltree.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rabpitz.classskilltree.server.entity.MirrorSelfEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

public class MirrorSelfRenderer extends HumanoidMobRenderer<MirrorSelfEntity, PlayerModel<MirrorSelfEntity>> {
    public MirrorSelfRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()
        ));
        ItemInHandRenderer itemRenderer = context.getItemInHandRenderer();
        this.addLayer(new ItemInHandLayer<>(this, itemRenderer));
    }

    @Override
    protected void scale(MirrorSelfEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.98F, 0.98F, 0.98F);
    }

    @Override
    public ResourceLocation getTextureLocation(MirrorSelfEntity entity) {
        if (entity.getOwnerId().isPresent()) {
            var ownerId = entity.getOwnerId().get();
            if (entity.level().getPlayerByUUID(ownerId) instanceof AbstractClientPlayer owner) {
                return owner.getSkinTextureLocation();
            }
            if (Minecraft.getInstance().getConnection() != null) {
                PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(ownerId);
                if (info != null) {
                    return info.getSkinLocation();
                }
            }
        }
        return DefaultPlayerSkin.getDefaultSkin(entity.getOwnerId().orElse(entity.getUUID()));
    }
}
