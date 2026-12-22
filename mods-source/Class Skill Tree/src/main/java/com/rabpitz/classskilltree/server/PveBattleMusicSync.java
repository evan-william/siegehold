package com.rabpitz.classskilltree.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "classskilltree")
public final class PveBattleMusicSync {
    private PveBattleMusicSync() {}

    private static void sendCurrentTrack(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.server.getCommands().performPrefixedCommand(
                    player.createCommandSourceStack().withPermission(4).withSuppressedOutput(),
                    "execute if score #Active PVE matches 1 if score #MusicMode PVE matches 1.. run function rb:pve/music/emit_current");
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        sendCurrentTrack(event);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        sendCurrentTrack(event);
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sendCurrentTrack(event);
    }
}
