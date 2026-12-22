package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.client.SkillTreeClient;
import com.rabpitz.classskilltree.data.SkillTreeState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncSkillTreePacket {
    private final SkillTreeState state;

    public SyncSkillTreePacket(SkillTreeState state) {
        this.state = state;
    }

    public void encode(FriendlyByteBuf buf) {
        state.encode(buf);
    }

    public static SyncSkillTreePacket decode(FriendlyByteBuf buf) {
        return new SyncSkillTreePacket(SkillTreeState.decode(buf));
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SkillTreeClient.openSynced(state)));
        context.setPacketHandled(true);
    }
}
