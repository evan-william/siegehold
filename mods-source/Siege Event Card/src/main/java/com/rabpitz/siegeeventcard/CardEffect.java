package com.rabpitz.siegeeventcard;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record CardEffect(EffectType type, int amount) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(type);
        buf.writeInt(amount);
    }

    public static CardEffect decode(FriendlyByteBuf buf) {
        return new CardEffect(buf.readEnum(EffectType.class), buf.readInt());
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", type.name());
        tag.putInt("amount", amount);
        return tag;
    }

    public static CardEffect load(CompoundTag tag) {
        try {
            return new CardEffect(EffectType.valueOf(tag.getString("type")), tag.getInt("amount"));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public String describe() {
        String value = amount > 0 ? "+" + amount : String.valueOf(amount);
        return switch (type) {
            case ENEMY_MAX_HEALTH_PERCENT -> "Enemy max health " + value + "%";
            case ENEMY_DAMAGE_PERCENT -> "Enemy damage " + value + "%";
            case ENEMY_SPEED_PERCENT -> "Enemy movement speed " + value + "%";
            case ENEMY_ARMOR_PERCENT -> "Enemy armor " + value + "%";
            case ENEMY_KNOCKBACK_RESIST_PERCENT -> "Enemy knockback resist " + value + "%";
            case ENEMY_MAGIC_RESIST_PERCENT -> "Enemy magic resistance " + value + "%";
            case ENEMY_FIRE_RESIST_PERCENT -> "Enemy fire resistance " + value + "%";
            case ENEMY_CRYO_RESIST_PERCENT -> "Enemy cryo resistance " + value + "%";
            case ENEMY_LIGHTNING_RESIST_PERCENT -> "Enemy lightning resistance " + value + "%";
            case ENEMY_HOLY_RESIST_PERCENT -> "Enemy holy resistance " + value + "%";
            case ENEMY_BLOOD_RESIST_PERCENT -> "Enemy blood resistance " + value + "%";
            case ENEMY_ENDER_RESIST_PERCENT -> "Enemy ender resistance " + value + "%";
            case ENEMY_NATURE_RESIST_PERCENT -> "Enemy nature resistance " + value + "%";
            case ENEMY_AQUA_RESIST_PERCENT -> "Enemy aqua resistance " + value + "%";
            case ENEMY_ABYSSAL_RESIST_PERCENT -> "Enemy abyssal resistance " + value + "%";
            case ENEMY_ELDRITCH_RESIST_PERCENT -> "Enemy eldritch resistance " + value + "%";
            case ENEMY_TECHNO_RESIST_PERCENT -> "Enemy technomancy resistance " + value + "%";
            case ENEMY_PROJECTILE_DAMAGE_PERCENT -> "Enemy projectile damage " + value + "%";
            case ENEMY_LIFESTEAL_PERCENT -> "Enemy lifesteal " + value + "%";
            case ENEMY_ATTACK_SPEED_PERCENT -> "Enemy attack speed " + value + "%";
            case ENEMY_HEALING_PERCENT -> "Enemy healing received " + value + "%";
            case PLAYER_DAMAGE_PERCENT -> "All player damage " + value + "%";
            case PLAYER_PROJECTILE_DAMAGE_PERCENT -> "All player projectile damage " + value + "%";
            case PLAYER_MAGIC_DAMAGE_PERCENT -> "All player magic damage " + value + "%";
            case PLAYER_FIRE_DAMAGE_PERCENT -> "All player fire damage " + value + "%";
            case PLAYER_CRYO_DAMAGE_PERCENT -> "All player cryo damage " + value + "%";
            case PLAYER_LIGHTNING_DAMAGE_PERCENT -> "All player lightning damage " + value + "%";
            case PLAYER_HOLY_DAMAGE_PERCENT -> "All player holy damage " + value + "%";
            case PLAYER_BLOOD_DAMAGE_PERCENT -> "All player blood damage " + value + "%";
            case PLAYER_ENDER_DAMAGE_PERCENT -> "All player ender damage " + value + "%";
            case PLAYER_NATURE_DAMAGE_PERCENT -> "All player nature damage " + value + "%";
            case PLAYER_AQUA_DAMAGE_PERCENT -> "All player aqua damage " + value + "%";
            case PLAYER_ABYSSAL_DAMAGE_PERCENT -> "All player abyssal damage " + value + "%";
            case PLAYER_ELDRITCH_DAMAGE_PERCENT -> "All player eldritch damage " + value + "%";
            case PLAYER_TECHNO_DAMAGE_PERCENT -> "All player technomancy damage " + value + "%";
            case PLAYER_MAX_HEALTH_PERCENT -> "All player max health " + value + "%";
            case PLAYER_ARMOR_PERCENT -> "All player armor " + value + "%";
            case PLAYER_SPEED_PERCENT -> "All player speed " + value + "%";
            case PLAYER_ATTACK_SPEED_PERCENT -> "All player attack speed " + value + "%";
            case PLAYER_CRIT_CHANCE_PERCENT -> "All player critical chance " + value + "%";
            case PLAYER_CRIT_DAMAGE_PERCENT -> "All player critical damage " + value + "%";
            case PLAYER_KNOCKBACK_RESIST_PERCENT -> "All player knockback resistance " + value + "%";
            case PLAYER_LIFESTEAL_PERCENT -> "All player lifesteal " + value + "%";
            case PLAYER_HEALING_PERCENT -> "All player healing received " + value + "%";
            case PLAYER_MAX_MANA_PERCENT -> "All player max mana " + value + "%";
            case PLAYER_MANA_REGEN_PERCENT -> "All player mana regen " + value + "%";
            case PLAYER_COOLDOWN_REDUCTION_PERCENT -> "All player spell cooldown reduction " + value + "%";
            case PLAYER_CAST_SPEED_PERCENT -> "All player cast speed " + value + "%";
            case PLAYER_MANA_COST_REDUCTION_PERCENT -> "All player mana cost reduction " + value + "%";
            case PLAYER_PERMANENT_SLOWNESS_LEVEL -> "All players permanent slowness " + amount;
            case RECRUIT_DAMAGE_PERCENT -> "Defender recruit damage " + value + "%";
            case RECRUIT_MAGIC_DAMAGE_PERCENT -> "Defender recruit magic damage " + value + "%";
            case RECRUIT_PROJECTILE_DAMAGE_PERCENT -> "Defender recruit projectile damage " + value + "%";
            case RECRUIT_HEALTH_PERCENT -> "Defender recruit max health " + value + "%";
            case RECRUIT_RESISTANCE_PERCENT -> "Defender recruit toughness " + value + "%";
            case RECRUIT_SPEED_PERCENT -> "Defender recruit movement speed " + value + "%";
            case RECRUIT_ATTACK_SPEED_PERCENT -> "Defender recruit attack speed " + value + "%";
            case RECRUIT_LIFESTEAL_PERCENT -> "Defender recruit lifesteal " + value + "%";
            case RECRUIT_KNOCKBACK_RESIST_PERCENT -> "Defender recruit knockback resistance " + value + "%";
            case ENEMY_PERMANENT_SLOWNESS_LEVEL -> "All enemies permanent slowness " + amount;
            case WAVE_CAP_FLAT -> "Enemy cap " + value;
            case COMMANDER_HEALTH_PERCENT -> "Commander health " + value + "%";
            case COMMANDER_DAMAGE_PERCENT -> "Commander damage " + value + "%";
            case REWARD_EMERALD_PERCENT -> "Wave emerald reward " + value + "%";
            case SKILL_TREE_POINTS -> "All players gain " + amount + " skill tree points";
            case NEXT_WAVE_ELITE_FLAT -> "Next waves gain " + amount + " elite pressure";
            case ALWAYS_NIGHT -> "World time locked to night";
        };
    }
}
