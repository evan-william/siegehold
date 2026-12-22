package com.rabpitz.recruitspellcompat;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(RecruitSpellCompat.MOD_ID)
public class RecruitSpellCompat {
    public static final String MOD_ID = "recruitspellcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RecruitSpellCompat() {
        RecruitSpellCompatNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, RecruitSpellCompatConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(RecruitSpellcastEvents.class);
        MinecraftForge.EVENT_BUS.register(RecruitBattleVoices.class);
    }
}
