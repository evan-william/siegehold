package com.rabpitz.classskilltree.client;

import com.rabpitz.classskilltree.network.OpenObservatoryPacket;
import net.minecraft.client.Minecraft;

public final class ObservatoryClientHandler {
    private ObservatoryClientHandler() {
    }

    public static void open(OpenObservatoryPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ObservatoryScreen screen) screen.update(packet);
        else minecraft.setScreen(new ObservatoryScreen(packet));
    }
}
