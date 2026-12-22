package com.rabpitz.classprogression.network;

import com.rabpitz.classprogression.ClassProgression;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ClassProgressionNetwork {
    private static final String PROTOCOL = "8";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ClassProgression.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );
    private static int packetId;

    private ClassProgressionNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(SelectClassPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SelectClassPacket::encode)
                .decoder(SelectClassPacket::decode)
                .consumerMainThread(SelectClassPacket::handle)
                .add();
        CHANNEL.messageBuilder(RequestProgressionPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RequestProgressionPacket::encode)
                .decoder(RequestProgressionPacket::decode)
                .consumerMainThread(RequestProgressionPacket::handle)
                .add();
        CHANNEL.messageBuilder(SyncProgressionPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncProgressionPacket::encode)
                .decoder(SyncProgressionPacket::decode)
                .consumerMainThread(SyncProgressionPacket::handle)
                .add();
        CHANNEL.messageBuilder(UpgradeSkillPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UpgradeSkillPacket::encode)
                .decoder(UpgradeSkillPacket::decode)
                .consumerMainThread(UpgradeSkillPacket::handle)
                .add();
        CHANNEL.messageBuilder(ClassNameTagPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ClassNameTagPacket::encode)
                .decoder(ClassNameTagPacket::decode)
                .consumerMainThread(ClassNameTagPacket::handle)
                .add();
    }
}
