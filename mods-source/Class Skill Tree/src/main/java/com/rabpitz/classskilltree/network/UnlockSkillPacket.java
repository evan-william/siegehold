package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.server.SkillTreeServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UnlockSkillPacket {
    private final String nodeId;

    public UnlockSkillPacket(String nodeId) {
        this.nodeId = nodeId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(nodeId);
    }

    public static UnlockSkillPacket decode(FriendlyByteBuf buf) {
        return new UnlockSkillPacket(buf.readUtf());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                SkillTreeServer.unlock(player, nodeId);
            }
        });
        context.setPacketHandled(true);
    }
}
