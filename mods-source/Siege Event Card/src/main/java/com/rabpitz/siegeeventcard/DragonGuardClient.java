package com.rabpitz.siegeeventcard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID, value = Dist.CLIENT)
public final class DragonGuardClient {
    private static final List<Arc> MESH = dome();

    private DragonGuardClient() {}

    @SubscribeEvent
    public static void render(RenderLivingEvent.Post<?, ?> event) {
        var tank = event.getEntity();
        if (!tank.isAlive() || tank.isInvisible() || tank.getCustomName() == null
                || !(tank.getCustomName().getContents() instanceof TranslatableContents name)
                || !DragonGuard.NAME.equals(name.getKey())) return;
        var camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null || camera.distanceToSqr(tank) > 48 * 48) return;
        var stack = event.getPoseStack();
        stack.pushPose();
        try {
            stack.translate(0, .12, 0);
            float age = tank.tickCount + event.getPartialTick();
            var vertices = event.getMultiBufferSource().getBuffer(RenderType.lines());
            for (Arc arc : MESH) {
                float wave = (float) Math.sin(age * .08 + arc.phase);
                int alpha = arc.base ? 170 : 70 + (int) (28 * wave);
                vertex(vertices, stack.last(), arc.a, arc, alpha);
                vertex(vertices, stack.last(), arc.b, arc, alpha);
            }
        } finally {
            stack.popPose();
        }
    }

    private static void vertex(VertexConsumer sink, PoseStack.Pose pose, Point p, Arc arc, int alpha) {
        sink.vertex(pose.pose(), p.x, p.y, p.z).color(arc.base ? 255 : 130, arc.base ? 193 : 210, arc.base ? 96 : 255, alpha)
                .normal(pose.normal(), arc.dx, arc.dy, arc.dz).endVertex();
    }

    private static List<Arc> dome() {
        List<Arc> arcs = new ArrayList<>();
        for (int ring = 0; ring < 4; ring++) {
            double pitch = ring * Math.PI / 9;
            for (int i = 0; i < 36; i++) {
                double yaw = i * Math.PI / 18;
                arcs.add(arc(point(yaw, pitch), point(yaw + Math.PI / 18, pitch), ring == 0, yaw));
            }
        }
        for (int rib = 0; rib < 8; rib++) {
            double yaw = rib * Math.PI / 4;
            for (int part = 0; part < 9; part++) {
                double pitch = part * Math.PI / 18;
                arcs.add(arc(point(yaw, pitch), point(yaw, pitch + Math.PI / 18), false, yaw));
            }
        }
        return List.copyOf(arcs);
    }

    private static Point point(double yaw, double pitch) {
        double r = DragonGuard.RADIUS * Math.cos(pitch);
        return new Point((float) (r * Math.cos(yaw)), (float) (3.2 * Math.sin(pitch)), (float) (r * Math.sin(yaw)));
    }

    private static Arc arc(Point a, Point b, boolean base, double phase) {
        float dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z;
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        return new Arc(a, b, dx / length, dy / length, dz / length, base, phase);
    }

    private record Point(float x, float y, float z) {}
    private record Arc(Point a, Point b, float dx, float dy, float dz, boolean base, double phase) {}
}
