package com.rabpitz.recruitspellcompat;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RecruitCastAnimationPacket(int entityId, boolean casting, int duration, String animation) {
    public static void encode(RecruitCastAnimationPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.entityId);
        buffer.writeBoolean(packet.casting);
        buffer.writeVarInt(packet.duration);
        buffer.writeUtf(packet.animation);
    }

    public static RecruitCastAnimationPacket decode(FriendlyByteBuf buffer) {
        return new RecruitCastAnimationPacket(buffer.readVarInt(), buffer.readBoolean(), buffer.readVarInt(), buffer.readUtf());
    }

    public static void handle(RecruitCastAnimationPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientRecruitCastAnimations.handle(packet));
        contextSupplier.get().setPacketHandled(true);
    }
}
