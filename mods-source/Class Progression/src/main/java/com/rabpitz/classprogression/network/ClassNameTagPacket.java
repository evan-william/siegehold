package com.rabpitz.classprogression.network;

import com.rabpitz.classprogression.client.ClassNameTags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record ClassNameTagPacket(UUID playerId, String path, String title) {
    public static ClassNameTagPacket decode(FriendlyByteBuf buffer) {
        return new ClassNameTagPacket(buffer.readUUID(), buffer.readUtf(32), buffer.readUtf(64));
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerId);
        buffer.writeUtf(path, 32);
        buffer.writeUtf(title, 64);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClassNameTags.receive(this));
        contextSupplier.get().setPacketHandled(true);
    }
}
