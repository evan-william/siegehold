package com.rabpitz.siegeeventcard;

import net.minecraft.server.level.ServerLevel;

/** Permanent player damage bonuses from cards, expressed in percentage points. */
public final class CardElementBonuses {
    private CardElementBonuses() {}

    public static int playerDamageBonus(ServerLevel level, String element) {
        EffectType type = switch (element) {
            case "fire" -> EffectType.PLAYER_FIRE_DAMAGE_PERCENT;
            case "cryo" -> EffectType.PLAYER_CRYO_DAMAGE_PERCENT;
            case "lightning" -> EffectType.PLAYER_LIGHTNING_DAMAGE_PERCENT;
            case "nature" -> EffectType.PLAYER_NATURE_DAMAGE_PERCENT;
            case "blood" -> EffectType.PLAYER_BLOOD_DAMAGE_PERCENT;
            case "holy" -> EffectType.PLAYER_HOLY_DAMAGE_PERCENT;
            case "ender" -> EffectType.PLAYER_ENDER_DAMAGE_PERCENT;
            case "aqua" -> EffectType.PLAYER_AQUA_DAMAGE_PERCENT;
            case "abyssal" -> EffectType.PLAYER_ABYSSAL_DAMAGE_PERCENT;
            case "eldritch" -> EffectType.PLAYER_ELDRITCH_DAMAGE_PERCENT;
            case "technomancy" -> EffectType.PLAYER_TECHNO_DAMAGE_PERCENT;
            default -> null;
        };
        return type == null ? 0 : CardSavedData.get(level).modifier(type);
    }
}
