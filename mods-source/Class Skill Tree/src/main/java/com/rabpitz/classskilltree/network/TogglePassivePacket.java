package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.server.SkillTreeServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TogglePassivePacket {
    private final String passiveId;

    public TogglePassivePacket(String passiveId) {
        this.passiveId = passiveId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(passiveId);
    }

    public static TogglePassivePacket decode(FriendlyByteBuf buf) {
        return new TogglePassivePacket(buf.readUtf());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) SkillTreeServer.togglePassive(player, passiveId);
        });
        context.setPacketHandled(true);
    }
}
