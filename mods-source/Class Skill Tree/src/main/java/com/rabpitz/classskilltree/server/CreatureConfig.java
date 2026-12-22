package com.rabpitz.classskilltree.server;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public final class CreatureConfig {
    public static final ForgeConfigSpec.BooleanValue SUN_BURN;
    private static final ForgeConfigSpec SPEC;

    static {
        var builder = new ForgeConfigSpec.Builder();
        SUN_BURN = builder.comment("Unhelmeted base Undead burn in direct sunlight. Lich is immune.")
                .define("undeadSunBurn", true);
        SPEC = builder.build();
    }

    private CreatureConfig() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "recruit-pve-creature.toml");
    }
}
