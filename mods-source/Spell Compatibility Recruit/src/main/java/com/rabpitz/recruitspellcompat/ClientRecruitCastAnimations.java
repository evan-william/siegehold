package com.rabpitz.recruitspellcompat;

import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientRecruitCastAnimations {
    private static final Map<Integer, CastVisual> CASTING = new ConcurrentHashMap<>();

    private ClientRecruitCastAnimations() {
    }

    public static void handle(RecruitCastAnimationPacket packet) {
        if (!packet.casting()) {
            CASTING.remove(packet.entityId());
            return;
        }
        long gameTime = Minecraft.getInstance().level == null ? 0L : Minecraft.getInstance().level.getGameTime();
        CASTING.put(packet.entityId(), new CastVisual(gameTime, gameTime + packet.duration() + 5L, packet.animation()));
    }

    public static CastVisual get(int entityId) {
        CastVisual visual = CASTING.get(entityId);
        if (visual == null) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.level.getGameTime() > visual.endsAt()) {
            CASTING.remove(entityId);
            return null;
        }
        return visual;
    }

    public record CastVisual(long startedAt, long endsAt, String animation) {
    }
}
