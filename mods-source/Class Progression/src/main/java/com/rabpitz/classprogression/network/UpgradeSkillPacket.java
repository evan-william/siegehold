package com.rabpitz.classprogression.network;

import com.rabpitz.classprogression.server.ClassProgressionServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UpgradeSkillPacket(int slot, int expectedLevel, String specialization) {
    public static UpgradeSkillPacket decode(FriendlyByteBuf buf) {
        return new UpgradeSkillPacket(buf.readUnsignedByte(), buf.readUnsignedByte(), buf.readUtf(64));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeByte(slot);
        buf.writeByte(expectedLevel);
        buf.writeUtf(specialization, 64);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        var context = ctx.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null)
                ClassProgressionServer.upgradeSkill(context.getSender(), slot, expectedLevel, specialization);
        });
        context.setPacketHandled(true);
    }
}
