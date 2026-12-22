package com.rabpitz.classskilltree.client;

import com.rabpitz.classskilltree.network.CombatPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class NecromancerPresentation {
    private static int musicTicks;
    private static int stormTicks;
    private static SimpleSoundInstance track;
    private static ClientLevel stormLevel;
    private static float rainBefore;
    private static float thunderBefore;

    private NecromancerPresentation() {}

    public static void receive(CombatPackets.March cue) {
        Minecraft game = Minecraft.getInstance();
        musicTicks = cue.musicTicks();
        stormTicks = cue.stormTicks();
        if (musicTicks > 0 && track == null) {
            track = new SimpleSoundInstance(SoundEvents.MUSIC_DISC_13.getLocation(), SoundSource.RECORDS,
                    1.6F, 1F, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
            game.getSoundManager().play(track);
        }
    }

    static boolean tick(ClientLevel level) {
        if (musicTicks > 0) musicTicks--;
        if ((level == null || musicTicks == 0) && track != null) {
            Minecraft.getInstance().getSoundManager().stop(track);
            track = null;
        }
        if (level != stormLevel && stormLevel != null) restore();
        if (level == null) {
            stormTicks = 0;
            musicTicks = 0;
            return false;
        }
        if (stormTicks <= 0) {
            if (stormLevel != null) restore();
            return false;
        }
        if (stormLevel == null) {
            stormLevel = level;
            rainBefore = level.getRainLevel(1F);
            thunderBefore = level.getThunderLevel(1F);
        }
        stormTicks--;
        level.setRainLevel(1F);
        level.setThunderLevel(1F);
        return true;
    }

    private static void restore() {
        stormLevel.setRainLevel(rainBefore);
        stormLevel.setThunderLevel(thunderBefore);
        stormLevel = null;
    }
}
