package com.rabpitz.siegespellreaction;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class SiegeSpellReactionApi {
    private SiegeSpellReactionApi() {
    }

    public static boolean applyElement(LivingEntity target, String elementName, Entity source, float baseDamage, int durationTicks, float strength, String reason) {
        Element element = Element.fromText(elementName);
        return element != null && applyElement(target, element, source, baseDamage, durationTicks, strength, reason);
    }

    public static boolean applyElement(LivingEntity target, Element element, Entity source, float baseDamage, int durationTicks, float strength, String reason) {
        return SiegeSpellReactionEvents.applyElement(target, element, source, baseDamage, durationTicks, strength, reason);
    }
}
