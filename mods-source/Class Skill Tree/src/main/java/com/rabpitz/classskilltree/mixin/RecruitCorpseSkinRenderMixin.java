package com.rabpitz.classskilltree.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rabpitz.classskilltree.client.RecruitRosterTextures;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import de.maxhenkel.corpse.entities.CorpseEntity;
import me.mss1r.recruitscorpsepatch.corpse.RecruitCorpseAppearance;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.mss1r.recruitscorpsepatch.client.RecruitCorpseClientRenderer", remap = false)
public abstract class RecruitCorpseSkinRenderMixin {
    @Inject(method = "renderCorpsePose", at = @At("HEAD"))
    private static void classskilltree$useOwnSkin(CorpseEntity corpse, AbstractRecruitEntity dummy,
            RecruitCorpseAppearance.Data appearance, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, CallbackInfo ci) {
        RecruitRosterTextures.beginCorpse(dummy.getUUID(), corpse.getUUID());
    }

    @Inject(method = "renderCorpsePose", at = @At("RETURN"))
    private static void classskilltree$endCorpse(CorpseEntity corpse, AbstractRecruitEntity dummy,
            RecruitCorpseAppearance.Data appearance, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, CallbackInfo ci) {
        RecruitRosterTextures.endCorpse();
    }
}
