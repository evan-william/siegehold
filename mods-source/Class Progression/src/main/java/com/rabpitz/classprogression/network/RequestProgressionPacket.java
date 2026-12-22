package com.rabpitz.classprogression.network;

import com.rabpitz.classprogression.server.ClassProgressionServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class RequestProgressionPacket {
    public static RequestProgressionPacket decode(FriendlyByteBuf buffer) {
        return new RequestProgressionPacket();
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) {
                ClassProgressionNetwork.CHANNEL.send(
                        PacketDistributor.PLAYER.with(context::getSender),
                        ClassProgressionServer.progressionView(context.getSender())
                );
            }
        });
        context.setPacketHandled(true);
    }
}
