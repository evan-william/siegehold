package com.rabpitz.siegeeventcard;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public final class ReputationNetwork {
    private ReputationNetwork() {
    }

    public static void sync(ServerPlayer player, boolean open, String notice) {
        CardSavedData data = CardSavedData.get(player.serverLevel());
        int wave = CardServer.score(player.serverLevel(), "#Wave", "PVE");
        CardNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                SyncReputationPacket.from(data, open, wave, notice));
    }

    public static void broadcast(net.minecraft.server.level.ServerLevel level, String notice) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            sync(player, false, notice);
        }
    }
}
