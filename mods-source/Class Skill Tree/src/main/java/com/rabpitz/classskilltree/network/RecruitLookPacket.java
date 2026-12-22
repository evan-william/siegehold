package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.client.RecruitRosterTextures;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record RecruitLookPacket(UUID unit, String skin) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(unit);
        buf.writeUtf(skin, 128);
    }

    public static RecruitLookPacket decode(FriendlyByteBuf buf) {
        return new RecruitLookPacket(buf.readUUID(), buf.readUtf(128));
    }

    public void handle(Supplier<NetworkEvent.Context> source) {
        var context = source.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RecruitRosterTextures.accept(this)));
        context.setPacketHandled(true);
    }
}
