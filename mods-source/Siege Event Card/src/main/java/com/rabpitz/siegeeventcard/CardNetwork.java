package com.rabpitz.siegeeventcard;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class CardNetwork {
    private static final String VERSION = "8";
    public static SimpleChannel CHANNEL;
    private static int id;

    private CardNetwork() {
    }

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(SiegeEventCard.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);
        CHANNEL.registerMessage(id++, RequestCardsPacket.class, RequestCardsPacket::encode, RequestCardsPacket::decode, RequestCardsPacket::handle);
        CHANNEL.registerMessage(id++, VoteCardPacket.class, VoteCardPacket::encode, VoteCardPacket::decode, VoteCardPacket::handle);
        CHANNEL.registerMessage(id++, SyncCardsPacket.class, SyncCardsPacket::encode, SyncCardsPacket::decode, SyncCardsPacket::handle);
        CHANNEL.registerMessage(id++, RequestReputationPacket.class, RequestReputationPacket::encode, RequestReputationPacket::decode, RequestReputationPacket::handle);
        CHANNEL.registerMessage(id++, SyncReputationPacket.class, SyncReputationPacket::encode, SyncReputationPacket::decode, SyncReputationPacket::handle);
        CHANNEL.registerMessage(id++, ReputationActionPacket.class, ReputationActionPacket::encode, ReputationActionPacket::decode, ReputationActionPacket::handle);
        AdminPackets.register(CHANNEL, id);
        CompanionPackets.register(CHANNEL, id + 2);
    }
}
