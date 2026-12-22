package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.ClassSkillTree;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class SkillTreeNetwork {
    private static final String VERSION = "20";
    public static SimpleChannel CHANNEL;
    private static int id;

    private SkillTreeNetwork() {}

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(ClassSkillTree.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);
        CHANNEL.registerMessage(id++, RequestSkillTreePacket.class, RequestSkillTreePacket::encode, RequestSkillTreePacket::decode, RequestSkillTreePacket::handle);
        CHANNEL.registerMessage(id++, UnlockSkillPacket.class, UnlockSkillPacket::encode, UnlockSkillPacket::decode, UnlockSkillPacket::handle);
        CHANNEL.registerMessage(id++, TogglePassivePacket.class, TogglePassivePacket::encode, TogglePassivePacket::decode, TogglePassivePacket::handle);
        CHANNEL.registerMessage(id++, SyncSkillTreePacket.class, SyncSkillTreePacket::encode, SyncSkillTreePacket::decode, SyncSkillTreePacket::handle);
        CHANNEL.registerMessage(id++, OpenObservatoryPacket.class, OpenObservatoryPacket::encode, OpenObservatoryPacket::decode, OpenObservatoryPacket::handle);
        CHANNEL.registerMessage(id++, RecruitLookPacket.class, RecruitLookPacket::encode, RecruitLookPacket::decode,
                RecruitLookPacket::handle, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CombatPackets.register(id);
    }
}
