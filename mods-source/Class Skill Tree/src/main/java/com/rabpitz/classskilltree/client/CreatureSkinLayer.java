package com.rabpitz.classskilltree.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD,modid="classskilltree")
public final class CreatureSkinLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation STANDARD=new ResourceLocation("classskilltree","textures/creature/undead_skin.png");
    private static final ResourceLocation THIN=new ResourceLocation("classskilltree","textures/creature/undead_skin_slim.png");
    private static final ResourceLocation EYES=new ResourceLocation("classskilltree","textures/creature/undead_eyes.png");
    private final ResourceLocation skin;

    private CreatureSkinLayer(PlayerRenderer renderer,boolean slim){
        super(renderer);
        skin=slim?THIN:STANDARD;
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.AddLayers event) {
        for(String type:event.getSkins()) {
            if(event.getSkin(type) instanceof PlayerRenderer renderer)
                renderer.addLayer(new CreatureSkinLayer(renderer,"slim".equals(type)));
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers,int light,AbstractClientPlayer actor,
                       float limbSwing,float limbStrength,float partial,float age,float yaw,float pitch) {
        var look=CreatureAppearance.lookup(actor.getUUID());
        if(look==null||look.form()<3||look.form()>4||actor.isInvisible())return;
        PlayerModel<AbstractClientPlayer> model=getParentModel();
        // Draw only the skin geometry. Jacket and sleeve layers retain the player's own texture.
        var base=buffers.getBuffer(RenderType.entityTranslucent(skin));
        float tint=look.lockdown()?.62F:1F;
        model.head.render(pose,base,light,OverlayTexture.NO_OVERLAY,tint,tint,tint,.73F);
        model.body.render(pose,base,light,OverlayTexture.NO_OVERLAY,tint,tint,tint,.73F);
        model.rightArm.render(pose,base,light,OverlayTexture.NO_OVERLAY,tint,tint,tint,.73F);
        model.leftArm.render(pose,base,light,OverlayTexture.NO_OVERLAY,tint,tint,tint,.73F);
        model.rightLeg.render(pose,base,light,OverlayTexture.NO_OVERLAY,tint,tint,tint,.73F);
        model.leftLeg.render(pose,base,light,OverlayTexture.NO_OVERLAY,tint,tint,tint,.73F);
        float glow=look.lockdown()?.28F:1F;
        model.head.render(pose,buffers.getBuffer(RenderType.entityTranslucentEmissive(EYES)),0xF000F0,
                OverlayTexture.NO_OVERLAY,glow,glow,glow,.93F);
    }
}
