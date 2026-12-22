package com.rabpitz.siegeeventcard;

import net.minecraftforge.fml.common.Mod;

@Mod(SiegeEventCard.MOD_ID)
public final class SiegeEventCard {
    public static final String MOD_ID = "siege_event_card";

    public SiegeEventCard() {
        CardRegistry.bootstrap();
        CardNetwork.register();
    }
}
