package com.rabpitz.classprogression.network;

import com.rabpitz.classprogression.server.ClassProgressionServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SelectClassPacket(String path, String tier, String classId, boolean random,
                                String base, String specialty, String affinity) {
    public static SelectClassPacket decode(FriendlyByteBuf buf) {
        return new SelectClassPacket(buf.readUtf(32), buf.readUtf(8), buf.readUtf(128),
                buf.readBoolean(), buf.readUtf(64), buf.readUtf(64), buf.readUtf(24));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(path, 32);
        buf.writeUtf(tier, 8);
        buf.writeUtf(classId, 128);
        buf.writeBoolean(random);
        buf.writeUtf(base, 64);
        buf.writeUtf(specialty, 64);
        buf.writeUtf(affinity, 24);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) {
                ClassProgressionServer.selectClass(context.getSender(), path, tier, classId, random, base, specialty, affinity);
            }
        });
        context.setPacketHandled(true);
    }
}
