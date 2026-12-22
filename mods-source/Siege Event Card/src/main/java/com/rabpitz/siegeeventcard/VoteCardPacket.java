package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record VoteCardPacket(UUID draftId, String cardId) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(draftId);
        buf.writeUtf(cardId, 128);
    }

    public static VoteCardPacket decode(FriendlyByteBuf buf) {
        return new VoteCardPacket(buf.readUUID(), buf.readUtf(128));
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getSender() != null) {
                CardServer.vote(ctx.get().getSender(), draftId, cardId);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
