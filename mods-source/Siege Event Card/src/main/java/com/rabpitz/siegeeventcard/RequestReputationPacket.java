package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class RequestReputationPacket {
    public void encode(FriendlyByteBuf buf) {
    }

    public static RequestReputationPacket decode(FriendlyByteBuf buf) {
        return new RequestReputationPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            if (context.get().getSender() != null) {
                ReputationNetwork.sync(context.get().getSender(), true, "");
            }
        });
        context.get().setPacketHandled(true);
    }
}
