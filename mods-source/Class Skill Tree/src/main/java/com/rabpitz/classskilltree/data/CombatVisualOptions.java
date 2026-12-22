package com.rabpitz.classskilltree.data;

import net.minecraftforge.common.ForgeConfigSpec;

public final class CombatVisualOptions {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue BLOOD_MOON_SKY;

    static {
        var builder=new ForgeConfigSpec.Builder();
        BLOOD_MOON_SKY=builder.comment("Show the local night sky during Blood Moon Rampage.")
                .define("bloodMoonSky",true);
        SPEC=builder.build();
    }

    private CombatVisualOptions() {}
}
