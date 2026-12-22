package com.rabpitz.siegeeventcard;

import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID, value = Dist.CLIENT)
public final class RaidArtilleryClient {
    private RaidArtilleryClient() {}

    @SubscribeEvent
    public static void hideMachineHitbox(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity() instanceof IronGolem hull) || hull.getCustomName() == null) return;
        String legacy = hull.getCustomName().getString();
        boolean marked = hull.getCustomName().getContents() instanceof TranslatableContents name
                && (name.getKey().equals(RaidArtillery.CANNON_NAME) || name.getKey().equals(RaidArtillery.HWACHA_NAME));
        boolean oldHull = hull.isInvisible() && (legacy.equals("Pirate Deck Cannon") || legacy.equals("Dynasty Hwacha"));
        if (marked || oldHull) {
            event.setCanceled(true);
        }
    }
}
