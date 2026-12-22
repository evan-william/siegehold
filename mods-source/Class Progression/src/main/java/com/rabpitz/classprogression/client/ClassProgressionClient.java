package com.rabpitz.classprogression.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rabpitz.classprogression.ClassProgression;
import com.rabpitz.classprogression.network.ClassProgressionNetwork;
import com.rabpitz.classprogression.network.RequestProgressionPacket;
import com.rabpitz.classprogression.network.SyncProgressionPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClassProgressionClient {
    public static final KeyMapping OPEN_SCREEN = new KeyMapping(
            "key.classprogression.open",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_L,
            "key.categories.classprogression"
    );

    private ClassProgressionClient() {
    }

    public static void openProgressionScreen(SyncProgressionPacket data) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof SpecializationUpgradeScreen screen && !data.specialty().isEmpty()) {
            screen.update(data);
            return;
        }
        minecraft.setScreen(new ClassProgressionScreen(data));
    }

    @Mod.EventBusSubscriber(modid = ClassProgression.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN_SCREEN);
        }
    }

    @Mod.EventBusSubscriber(modid = ClassProgression.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onKey(InputEvent.Key event) {
            Minecraft minecraft = Minecraft.getInstance();
            while (OPEN_SCREEN.consumeClick()) {
                if (minecraft.player != null) {
                    ClassProgressionNetwork.CHANNEL.sendToServer(new RequestProgressionPacket());
                }
            }
        }
    }
}
