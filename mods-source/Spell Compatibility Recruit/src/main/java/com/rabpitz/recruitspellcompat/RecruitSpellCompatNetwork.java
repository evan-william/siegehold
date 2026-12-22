package com.rabpitz.recruitspellcompat;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class RecruitSpellCompatNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(RecruitSpellCompat.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private RecruitSpellCompatNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(RecruitCastAnimationPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RecruitCastAnimationPacket::encode)
                .decoder(RecruitCastAnimationPacket::decode)
                .consumerMainThread(RecruitCastAnimationPacket::handle)
                .add();
    }
}
