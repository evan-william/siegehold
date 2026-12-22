package com.rabpitz.classskilltree.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

@Mod.EventBusSubscriber(modid = "classskilltree", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PveBattleMusicLoops {
    private static final Set<String> TRACKS = Set.of(
            "arena1", "arena2", "mini1", "mini2",
            "cauldron", "wildfire", "kermetic", "shattered",
            "summit", "ghast", "ancient", "metaluna",
            "ascension", "menta_menardi", "boss", "wither_storm",
            "necromancer", "broken_heart_of_ender", "redstone_monstrosity", "porcus_humungous",
            "ancient_guardian", "enderman", "recruit_raid_general_01", "recruit_raid_general_02",
            "recruit_raid_general_03", "recruit_raid_japanese_01", "recruit_raid_japanese_02", "recruit_raid_japanese_03",
            "recruit_raid_dragon_01", "recruit_raid_dragon_02", "recruit_raid_dragon_03", "recruit_raid_dragon_04",
            "recruit_raid_hexbound_01", "recruit_raid_hexbound_02", "recruit_raid_hexbound_03", "recruit_raid_pirate_01",
            "recruit_raid_pirate_02", "recruit_raid_multi_faction"
    );
    private static SoundInstance current;

    private PveBattleMusicLoops() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void loop(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null || !isBattleTrack(sound)) return;
        if (current != null) Minecraft.getInstance().getSoundManager().stop(current);
        current = new SimpleSoundInstance(sound.getLocation(), sound.getSource(), 1, 1, RandomSource.create(),
                true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        event.setSound(current);
    }

    static boolean isBattleTrack(SoundInstance sound) {
        return (sound.getSource() == SoundSource.RECORDS || sound.getSource() == SoundSource.MUSIC)
                && "battlemusic".equals(sound.getLocation().getNamespace()) && TRACKS.contains(sound.getLocation().getPath());
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (current != null) Minecraft.getInstance().getSoundManager().stop(current);
        current = null;
    }
}
