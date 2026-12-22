package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.client.ObservatoryClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record OpenObservatoryPacket(List<String> nextWave, List<String> faction,
                                    List<String> mutations, List<String> battlefield) {
    public void encode(FriendlyByteBuf buf) {
        writeList(buf, nextWave);
        writeList(buf, faction);
        writeList(buf, mutations);
        writeList(buf, battlefield);
    }

    public static OpenObservatoryPacket decode(FriendlyByteBuf buf) {
        return new OpenObservatoryPacket(readList(buf), readList(buf), readList(buf), readList(buf));
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ObservatoryClientHandler.open(this)));
        context.setPacketHandled(true);
    }

    private static void writeList(FriendlyByteBuf buf, List<String> lines) {
        buf.writeVarInt(lines.size());
        for (String line : lines) buf.writeUtf(line, 512);
    }

    private static List<String> readList(FriendlyByteBuf buf) {
        int size = Math.min(32, Math.max(0, buf.readVarInt()));
        List<String> lines = new ArrayList<>(size);
        for (int i = 0; i < size; i++) lines.add(buf.readUtf(512));
        return List.copyOf(lines);
    }
}
