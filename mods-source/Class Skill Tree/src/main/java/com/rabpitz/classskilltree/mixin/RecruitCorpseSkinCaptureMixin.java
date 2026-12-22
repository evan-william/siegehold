package com.rabpitz.classskilltree.mixin;

import com.talhanation.recruits.entities.AbstractInventoryEntity;
import de.maxhenkel.corpse.entities.CorpseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "me.mss1r.recruitscorpsepatch.corpse.RecruitCorpseSpawner", remap = false)
public abstract class RecruitCorpseSkinCaptureMixin {
    @ModifyVariable(method = "spawnCorpse", at = @At("STORE"), ordinal = 0)
    private static CorpseEntity classskilltree$copyRecruitSkin(CorpseEntity corpse, AbstractInventoryEntity recruit) {
        String texture = recruit.getPersistentData().getString("PVERecruitRosterSkin");
        if (!texture.isEmpty()) corpse.getPersistentData().putString("PVERecruitRosterSkin", texture);
        return corpse;
    }
}
