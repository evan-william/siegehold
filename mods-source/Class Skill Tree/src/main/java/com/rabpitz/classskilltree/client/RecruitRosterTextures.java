package com.rabpitz.classskilltree.client;

import com.rabpitz.classskilltree.network.RecruitLookPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RecruitRosterTextures {
    private static final Map<UUID, ResourceLocation> TRACKED = new HashMap<>();
    private static ClientLevel level;
    private static UUID corpseDummy;
    private static ResourceLocation corpseTexture;

    private RecruitRosterTextures() {}

    public static void accept(RecruitLookPacket packet) {
        resetOnLevelChange();
        if (packet.skin().isEmpty()) TRACKED.remove(packet.unit());
        else TRACKED.put(packet.unit(), new ResourceLocation("classskilltree", "textures/recruit_roster/" + packet.skin() + ".png"));
    }

    public static ResourceLocation lookup(UUID unit) {
        resetOnLevelChange();
        return unit.equals(corpseDummy) ? corpseTexture : TRACKED.get(unit);
    }

    public static void beginCorpse(UUID dummy, UUID corpse) {
        resetOnLevelChange();
        corpseDummy = dummy;
        corpseTexture = TRACKED.get(corpse);
    }

    public static void endCorpse() {
        corpseDummy = null;
        corpseTexture = null;
    }

    private static void resetOnLevelChange() {
        ClientLevel current = Minecraft.getInstance().level;
        if (level != current) {
            TRACKED.clear();
            level = current;
        }
    }
}
