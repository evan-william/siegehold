package com.rabpitz.classskilltree.mixin;

import com.rabpitz.classskilltree.client.RecruitRosterTextures;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class CompanionPlayerSkinMixin {
    @Inject(method = {"getSkinTextureLocation", "m_108560_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void classskilltree$applyCompanionSkin(CallbackInfoReturnable<ResourceLocation> result) {
        var player = (AbstractClientPlayer) (Object) this;
        var skin = RecruitRosterTextures.lookup(player.getUUID());
        if (skin != null) result.setReturnValue(skin);
    }

    @Inject(method = {"getModelName", "m_108564_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void classskilltree$useRecruitSkinModel(CallbackInfoReturnable<String> result) {
        var player = (AbstractClientPlayer) (Object) this;
        if (RecruitRosterTextures.lookup(player.getUUID()) != null) result.setReturnValue("default");
    }
}
