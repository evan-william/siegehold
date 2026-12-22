package com.rabpitz.attributeskilltreeview.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rabpitz.attributeskilltreeview.AttributeSkillTreeView;
import com.rabpitz.attributeskilltreeview.compat.SkillTreeSnapshot;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class AttributeViewClient {
    private static final KeyMapping OPEN = new KeyMapping(
            "key.attributeskilltreeview.open",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            "key.categories.attributeskilltreeview"
    );

    private AttributeViewClient() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.register(AttributeViewClient.class);
    }

    public static void openScreen() {
        Minecraft minecraft = Minecraft.getInstance();
        SkillTreeSnapshot.requestRefresh();
        minecraft.setScreen(new AttributeViewScreen());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN.consumeClick()) {
            if (minecraft.screen == null) {
                openScreen();
            }
        }
    }

    @Mod.EventBusSubscriber(modid = AttributeSkillTreeView.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {
        }

        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(OPEN);
        }
    }
}
