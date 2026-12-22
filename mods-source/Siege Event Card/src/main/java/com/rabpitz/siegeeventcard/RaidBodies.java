package com.rabpitz.siegeeventcard;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.fml.ModList;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.UUID;

final class RaidBodies {
    private static final String HEIGHT = "PVERaidHeightCm";
    private static final UUID HEALTH = UUID.fromString("27bf4105-5446-4245-93ff-1323709f8f8c");
    private static final UUID DAMAGE = UUID.fromString("a6c547d4-13f1-4812-85be-01bd16b0c6b7");
    private static final UUID SPEED = UUID.fromString("8611155a-a517-4b8d-bbe2-d43cc462a74d");

    private RaidBodies() {}

    static void refresh(LivingEntity unit, boolean officer) {
        if (!(unit instanceof AbstractRecruitEntity) || unit.getTags().contains(RaidSpecialUnits.EMPEROR)
                || !unit.getTags().contains("PVERecruitEnemy")
                || !unit.getTags().contains("PVEEnemy")) return;
        int height = height(unit, officer);
        var persist = unit.getPersistentData();
        if (persist.getInt(HEIGHT) == height) return;
        float previous = unit.getMaxHealth();
        float fraction = previous > 0 ? unit.getHealth() / previous : 1;
        double difference = Math.min(1.5, (height - 180) / 20.0);
        apply(unit, Attributes.MAX_HEALTH, HEALTH, difference * .16);
        apply(unit, Attributes.ATTACK_DAMAGE, DAMAGE, difference * .14);
        apply(unit, Attributes.MOVEMENT_SPEED, SPEED, difference * -.18);
        if (unit.isAlive()) unit.setHealth(unit.getMaxHealth() * fraction);
        if (ModList.get().isLoaded("pehkui")) {
            var scale = ScaleTypes.BASE.getScaleData(unit);
            scale.setScaleTickDelay(0);
            scale.setScale(height / 180F);
            scale.setTargetScale(height / 180F);
            unit.refreshDimensions();
        }
        persist.putInt(HEIGHT, height);
    }

    static int height(LivingEntity unit, boolean officer) {
        return unit.getTags().contains(DragonGuard.TAG) ? 250 : unit.getTags().contains(RaidSpecialUnits.EMPEROR)
                ? 243 : officer ? 200 : centimetres(unit.getUUID());
    }

    static int centimetres(UUID id) {
        return 160 + Math.floorMod(id.hashCode(), 41);
    }

    private static void apply(LivingEntity unit, Attribute attribute, UUID id, double amount) {
        var instance = unit.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (amount != 0) instance.addPermanentModifier(new AttributeModifier(id, "Siege Recruit Build",
                amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
}
