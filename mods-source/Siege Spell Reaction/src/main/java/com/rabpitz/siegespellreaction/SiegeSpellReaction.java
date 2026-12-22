package com.rabpitz.siegespellreaction;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(SiegeSpellReaction.MOD_ID)
public class SiegeSpellReaction {
    public static final String MOD_ID = "siege_spell_reaction";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SiegeSpellReaction() {
        MinecraftForge.EVENT_BUS.register(SiegeSpellReactionEvents.class);
    }
}
