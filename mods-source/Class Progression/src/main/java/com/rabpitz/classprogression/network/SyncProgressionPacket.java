package com.rabpitz.classprogression.network;

import com.rabpitz.classprogression.client.ClassProgressionClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SyncProgressionPacket(String path, String chosenSummary, String base, String specialty,
                                    int highestClaimed, String affinity, int upgrades) {
    public static SyncProgressionPacket decode(FriendlyByteBuf buf) {
        return new SyncProgressionPacket(buf.readUtf(32), buf.readUtf(1024), buf.readUtf(64),
                buf.readUtf(64), buf.readVarInt(), buf.readUtf(24), buf.readVarInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(path, 32);
        buf.writeUtf(chosenSummary, 1024);
        buf.writeUtf(base, 64);
        buf.writeUtf(specialty, 64);
        buf.writeVarInt(highestClaimed);
        buf.writeUtf(affinity, 24);
        buf.writeVarInt(upgrades);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClassProgressionClient.openProgressionScreen(this)));
        context.setPacketHandled(true);
    }
}
