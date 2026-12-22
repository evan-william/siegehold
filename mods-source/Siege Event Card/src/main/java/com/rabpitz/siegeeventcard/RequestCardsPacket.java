package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class RequestCardsPacket {
    public void encode(FriendlyByteBuf buf) {
    }

    public static RequestCardsPacket decode(FriendlyByteBuf buf) {
        return new RequestCardsPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getSender() != null) {
                CardServer.requestOpen(ctx.get().getSender());
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
