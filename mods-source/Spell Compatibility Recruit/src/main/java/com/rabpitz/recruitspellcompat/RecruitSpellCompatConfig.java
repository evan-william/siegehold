package com.rabpitz.recruitspellcompat;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class RecruitSpellCompatConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.DoubleValue MAX_MANA;
    public static final ForgeConfigSpec.DoubleValue MANA_REGEN_PER_SECOND;
    public static final ForgeConfigSpec.DoubleValue MANA_COST_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue MIN_CAST_INTERVAL_TICKS;
    public static final ForgeConfigSpec.IntValue MAX_CAST_INTERVAL_TICKS;
    public static final ForgeConfigSpec.DoubleValue MAX_CAST_RANGE;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_LINE_OF_SIGHT;
    public static final ForgeConfigSpec.BooleanValue ALLOW_SUMMON_SPELLS;
    public static final ForgeConfigSpec.IntValue MAX_SUMMONS_PER_RECRUIT;
    public static final ForgeConfigSpec.IntValue SUMMON_LIFETIME_TICKS;
    public static final ForgeConfigSpec.DoubleValue SUMMON_COOLDOWN_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLISTED_SPELLS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("recruit_spellcasting");
        ENABLED = builder.comment("Master switch for recruit spellcasting.").define("enabled", true);
        MAX_MANA = builder.comment("Base internal mana pool used by recruits. The effective pool can grow to fit more expensive equipped spells.")
                .defineInRange("maxMana", 1500.0, 1.0, 10000.0);
        MANA_REGEN_PER_SECOND = builder.comment("Internal mana regenerated per second.").defineInRange("manaRegenPerSecond", 6.0, 0.0, 1000.0);
        MANA_COST_MULTIPLIER = builder.comment("Multiplier applied to spell mana costs for recruits.").defineInRange("manaCostMultiplier", 1.0, 0.0, 100.0);
        MIN_CAST_INTERVAL_TICKS = builder.comment("Minimum global delay after a recruit casts.").defineInRange("minCastIntervalTicks", 60, 1, 72000);
        MAX_CAST_INTERVAL_TICKS = builder.comment("Maximum global delay after a recruit casts.").defineInRange("maxCastIntervalTicks", 120, 1, 72000);
        MAX_CAST_RANGE = builder.comment("Maximum target range for spellcasting.").defineInRange("maxCastRange", 24.0, 1.0, 128.0);
        REQUIRE_LINE_OF_SIGHT = builder.comment("If true, recruits only cast when they can see the target.").define("requireLineOfSight", true);
        ALLOW_SUMMON_SPELLS = builder.comment("If false, likely summon spells are skipped.").define("allowSummonSpells", true);
        MAX_SUMMONS_PER_RECRUIT = builder.comment("Maximum nearby tagged summons owned by one recruit.").defineInRange("maxSummonsPerRecruit", 2, 0, 64);
        SUMMON_LIFETIME_TICKS = builder.comment("Tagged recruit summons are removed after this many ticks.").defineInRange("summonLifetimeTicks", 600, 20, 72000);
        SUMMON_COOLDOWN_MULTIPLIER = builder.comment("Likely summon spells get longer cooldowns.").defineInRange("summonCooldownMultiplier", 2.0, 1.0, 20.0);
        BLACKLISTED_SPELLS = builder.comment("Spell ids to skip, for example irons_spellbooks:raise_dead.")
                .defineList("blacklistedSpells", List.of(), value -> value instanceof String);
        builder.pop();

        SPEC = builder.build();
    }

    private RecruitSpellCompatConfig() {
    }
}
