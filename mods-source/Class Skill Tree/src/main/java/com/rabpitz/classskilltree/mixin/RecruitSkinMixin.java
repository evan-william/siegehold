package com.rabpitz.classskilltree.mixin;

import com.rabpitz.classskilltree.client.CreatureAppearance;
import com.talhanation.recruits.client.render.RecruitHumanRenderer;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RecruitHumanRenderer.class, remap = false)
public abstract class RecruitSkinMixin {
    @Inject(method = "getTextureLocation(Lcom/talhanation/recruits/entities/AbstractRecruitEntity;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void classskilltree$pickSummonSkin(AbstractRecruitEntity unit, CallbackInfoReturnable<ResourceLocation> result) {
        ResourceLocation replacement = CreatureAppearance.summonSkin(unit.getUUID());
        if (replacement == null) replacement = com.rabpitz.classskilltree.client.RecruitRosterTextures.lookup(unit.getUUID());
        if (replacement != null) result.setReturnValue(replacement);
    }
}
