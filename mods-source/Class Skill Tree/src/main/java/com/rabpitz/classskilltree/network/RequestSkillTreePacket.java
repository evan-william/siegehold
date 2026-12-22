package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.server.SkillTreeServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RequestSkillTreePacket {
    public void encode(FriendlyByteBuf buf) {
    }

    public static RequestSkillTreePacket decode(FriendlyByteBuf buf) {
        return new RequestSkillTreePacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                SkillTreeServer.requestSync(player);
            }
        });
        context.setPacketHandled(true);
    }
}
