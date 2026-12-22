package com.rabpitz.recruitspellcompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = RecruitSpellCompat.MOD_ID, value = Dist.CLIENT)
public final class ClientCommanderAudio {
    private static final float DUCK_GAIN = 0.30F;
    private static final Map<SoundInstance, Integer> COMMANDER_LINES = new IdentityHashMap<>();
    private static float musicGain = 1.0F;
    private static int audioTick;

    private ClientCommanderAudio() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onSound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null || Minecraft.getInstance().level == null) {
            return;
        }
        ResourceLocation id = sound.getLocation();
        if ((sound.getSource() == SoundSource.MASTER || sound.getSource() == SoundSource.VOICE)
                && "recruitvoice".equals(id.getNamespace())
                && id.getPath().startsWith("commander.")
                && Minecraft.getInstance().options.getSoundSourceVolume(sound.getSource()) > 0.0F) {
            // The audio channel can take a few ticks to report as playing after this event.
            COMMANDER_LINES.put(sound, audioTick + 6);
        } else if ((sound.getSource() == SoundSource.RECORDS || sound.getSource() == SoundSource.MUSIC)
                && "battlemusic".equals(id.getNamespace()) && !"battle_lost".equals(id.getPath())
                && !(sound instanceof DuckableMusic)) {
            event.setSound(new DuckableMusic(sound));
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            COMMANDER_LINES.clear();
            musicGain = 1.0F;
            audioTick = 0;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        audioTick++;
        SoundManager manager = minecraft.getSoundManager();
        COMMANDER_LINES.entrySet().removeIf(entry -> audioTick >= entry.getValue() && !manager.isActive(entry.getKey()));
        boolean speaking = !COMMANDER_LINES.isEmpty();
        float target = speaking ? DUCK_GAIN : 1.0F;
        musicGain += (target - musicGain) * (speaking ? 0.65F : 0.18F);
        if (Math.abs(musicGain - target) < 0.002F) {
            musicGain = target;
        }
    }

    // A tickable wrapper lets the existing track keep playing from the same audio channel
    // while Minecraft applies the changing gain to it.
    private record DuckableMusic(SoundInstance delegate) implements TickableSoundInstance {
        @Override public ResourceLocation getLocation() { return delegate.getLocation(); }
        @Override public WeighedSoundEvents resolve(SoundManager manager) { return delegate.resolve(manager); }
        @Override public Sound getSound() { return delegate.getSound(); }
        @Override public SoundSource getSource() { return delegate.getSource(); }
        @Override public boolean isLooping() { return delegate.isLooping(); }
        @Override public boolean isRelative() { return delegate.isRelative(); }
        @Override public int getDelay() { return delegate.getDelay(); }
        @Override public float getVolume() { return delegate.getVolume() * musicGain; }
        @Override public float getPitch() { return delegate.getPitch(); }
        @Override public double getX() { return delegate.getX(); }
        @Override public double getY() { return delegate.getY(); }
        @Override public double getZ() { return delegate.getZ(); }
        @Override public Attenuation getAttenuation() { return delegate.getAttenuation(); }
        @Override public boolean canStartSilent() { return delegate.canStartSilent(); }
        @Override public boolean canPlaySound() { return delegate.canPlaySound(); }

        @Override
        public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean loop) {
            return delegate.getStream(buffers, sound, loop);
        }

        @Override
        public boolean isStopped() {
            return delegate instanceof TickableSoundInstance tickable && tickable.isStopped();
        }

        @Override
        public void tick() {
            if (delegate instanceof TickableSoundInstance tickable) {
                tickable.tick();
            }
        }
    }
}
