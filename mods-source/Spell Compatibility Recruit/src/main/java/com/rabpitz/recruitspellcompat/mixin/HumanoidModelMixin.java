package com.rabpitz.recruitspellcompat.mixin;

import com.rabpitz.recruitspellcompat.ClientRecruitCastAnimations;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
    private void recruitSpellCompat$castingPose(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                                 float netHeadYaw, float headPitch, CallbackInfo callbackInfo) {
        recruitSpellCompat$applyCastingPose(entity, ageInTicks);
    }

    // Production Forge uses the SRG method name. This fallback keeps the mixin working without a generated refmap.
    @Inject(method = "m_6973_(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), remap = false, require = 0)
    private void recruitSpellCompat$castingPoseSrg(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                                    float netHeadYaw, float headPitch, CallbackInfo callbackInfo) {
        recruitSpellCompat$applyCastingPose(entity, ageInTicks);
    }

    private void recruitSpellCompat$applyCastingPose(T entity, float ageInTicks) {
        if (!(entity instanceof AbstractRecruitEntity)) {
            return;
        }
        ClientRecruitCastAnimations.CastVisual visual = ClientRecruitCastAnimations.get(entity.getId());
        if (visual == null) {
            return;
        }

        // Matches the alternating arm and torso movement of Iron's Spellbooks long_cast animation.
        float phase = (ageInTicks * 0.2F) % Mth.TWO_PI;
        float wave = (Mth.sin(phase) + 1.0F) * 0.5F;
        body.yRot = Mth.lerp(wave, Mth.DEG_TO_RAD * -12.39135F, Mth.DEG_TO_RAD * 9.91493F);
        body.zRot = Mth.lerp(wave, Mth.DEG_TO_RAD * -1.6575F, Mth.DEG_TO_RAD * 1.31598F);

        rightArm.xRot = Mth.lerp(wave, Mth.DEG_TO_RAD * -128.86978F, Mth.DEG_TO_RAD * -195.32778F);
        rightArm.yRot = Mth.lerp(wave, Mth.DEG_TO_RAD * 53.97713F, Mth.DEG_TO_RAD * 61.13067F);
        rightArm.zRot = Mth.lerp(wave, Mth.DEG_TO_RAD * -9.24237F, Mth.DEG_TO_RAD * -60.22278F);

        leftArm.xRot = Mth.lerp(wave, Mth.DEG_TO_RAD * -155.16069F, Mth.DEG_TO_RAD * -146.69282F);
        leftArm.yRot = Mth.lerp(wave, Mth.DEG_TO_RAD * -17.48911F, Mth.DEG_TO_RAD * -19.5307F);
        leftArm.zRot = Mth.lerp(wave, Mth.DEG_TO_RAD * 31.49601F, Mth.DEG_TO_RAD * 36.30681F);
    }
}
