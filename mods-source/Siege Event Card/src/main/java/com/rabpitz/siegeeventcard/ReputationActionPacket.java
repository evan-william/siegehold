package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.Locale;
import java.util.function.Supplier;

public record ReputationActionPacket(String action, int factionId) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(action, 32);
        buf.writeInt(factionId);
    }

    public static ReputationActionPacket decode(FriendlyByteBuf buf) {
        return new ReputationActionPacket(buf.readUtf(32), buf.readInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null) return;
            SiegeFaction faction = SiegeFaction.byId(factionId);
            switch (action.toLowerCase(Locale.ROOT)) {
                case "request" -> ReputationRuntime.requestAlliance(player, faction);
                case "accept" -> ReputationRuntime.acceptAlliance(player, faction);
                case "reject" -> ReputationRuntime.rejectAlliance(player, faction);
                case "break" -> ReputationRuntime.breakAlliance(player);
                case "betray" -> ReputationRuntime.betrayAlliance(player);
                default -> {
                }
            }
            ReputationNetwork.sync(player, false, "");
        });
        context.get().setPacketHandled(true);
    }
}
