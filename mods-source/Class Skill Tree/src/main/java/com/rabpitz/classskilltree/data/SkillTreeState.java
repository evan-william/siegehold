package com.rabpitz.classskilltree.data;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SkillTreeState {
    public final String path;
    public final int level;
    public final int xp;
    public final int xpToNext;
    public final int points;
    public final Set<String> unlocked;
    public final Set<String> secretTechniques;
    public final List<String> equippedPassives;
    public final int aldousStacks;
    public final Map<String, Integer> passiveCooldowns;
    public final String progressionTier;
    public final String progressionClassId;
    public final String specialization;
    public final Map<String, Double> specializationBonus;

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked) {
        this(path, level, xp, xpToNext, points, unlocked, Set.of(), List.of(), 0, Map.of());
    }

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked, List<String> equippedPassives) {
        this(path, level, xp, xpToNext, points, unlocked, Set.of(), equippedPassives, 0, Map.of());
    }

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked, List<String> equippedPassives, int aldousStacks) {
        this(path, level, xp, xpToNext, points, unlocked, Set.of(), equippedPassives, aldousStacks, Map.of());
    }

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked, Set<String> secretTechniques, List<String> equippedPassives, int aldousStacks) {
        this(path, level, xp, xpToNext, points, unlocked, secretTechniques, equippedPassives, aldousStacks, Map.of());
    }

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked, Set<String> secretTechniques, List<String> equippedPassives, int aldousStacks, Map<String, Integer> passiveCooldowns) {
        this(path, level, xp, xpToNext, points, unlocked, secretTechniques, equippedPassives, aldousStacks, passiveCooldowns, "D", "");
    }

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked, Set<String> secretTechniques, List<String> equippedPassives, int aldousStacks, Map<String, Integer> passiveCooldowns, String progressionTier, String progressionClassId) {
        this(path, level, xp, xpToNext, points, unlocked, secretTechniques, equippedPassives, aldousStacks, passiveCooldowns,
                progressionTier, progressionClassId, "", Map.of());
    }

    public SkillTreeState(String path, int level, int xp, int xpToNext, int points, Set<String> unlocked,
                          Set<String> secretTechniques, List<String> equippedPassives, int aldousStacks,
                          Map<String, Integer> passiveCooldowns, String progressionTier, String progressionClassId,
                          String specialization, Map<String, Double> specializationBonus) {
        this.path = path;
        this.level = level;
        this.xp = xp;
        this.xpToNext = xpToNext;
        this.points = points;
        this.unlocked = new LinkedHashSet<>(unlocked);
        this.secretTechniques = new LinkedHashSet<>(secretTechniques);
        this.equippedPassives = new ArrayList<>(equippedPassives);
        this.aldousStacks = aldousStacks;
        this.passiveCooldowns = new LinkedHashMap<>(passiveCooldowns);
        this.progressionTier = progressionTier == null || progressionTier.isBlank() ? "D" : progressionTier;
        this.progressionClassId = progressionClassId == null ? "" : progressionClassId;
        this.specialization = specialization;
        this.specializationBonus = Map.copyOf(specializationBonus);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(path);
        buf.writeVarInt(level);
        buf.writeVarInt(xp);
        buf.writeVarInt(xpToNext);
        buf.writeVarInt(points);
        buf.writeVarInt(unlocked.size());
        for (String id : unlocked) buf.writeUtf(id);
        buf.writeVarInt(secretTechniques.size());
        for (String id : secretTechniques) buf.writeUtf(id);
        buf.writeVarInt(equippedPassives.size());
        for (String id : equippedPassives) buf.writeUtf(id);
        buf.writeVarInt(aldousStacks);
        buf.writeVarInt(passiveCooldowns.size());
        for (Map.Entry<String, Integer> entry : passiveCooldowns.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeVarInt(Math.max(0, entry.getValue()));
        }
        buf.writeUtf(progressionTier);
        buf.writeUtf(progressionClassId);
        buf.writeUtf(specialization);
        buf.writeVarInt(specializationBonus.size());
        specializationBonus.forEach((key, value) -> {
            buf.writeUtf(key);
            buf.writeDouble(value);
        });
    }

    public static SkillTreeState decode(FriendlyByteBuf buf) {
        String path = buf.readUtf();
        int level = buf.readVarInt();
        int xp = buf.readVarInt();
        int xpToNext = buf.readVarInt();
        int points = buf.readVarInt();
        int unlockedSize = buf.readVarInt();
        Set<String> unlocked = new LinkedHashSet<>();
        for (int i = 0; i < unlockedSize; i++) unlocked.add(buf.readUtf());
        Set<String> secretTechniques = new LinkedHashSet<>();
        if (buf.readableBytes() > 0) {
            int secretSize = buf.readVarInt();
            for (int i = 0; i < secretSize; i++) secretTechniques.add(buf.readUtf());
        }
        List<String> equipped = new ArrayList<>();
        if (buf.readableBytes() > 0) {
            int equippedSize = buf.readVarInt();
            for (int i = 0; i < equippedSize; i++) equipped.add(buf.readUtf());
        }
        int aldousStacks = buf.readableBytes() > 0 ? buf.readVarInt() : 0;
        Map<String, Integer> cooldowns = new LinkedHashMap<>();
        if (buf.readableBytes() > 0) {
            int cooldownSize = buf.readVarInt();
            for (int i = 0; i < cooldownSize; i++) cooldowns.put(buf.readUtf(), buf.readVarInt());
        }
        String progressionTier = buf.readableBytes() > 0 ? buf.readUtf() : "D";
        String progressionClassId = buf.readableBytes() > 0 ? buf.readUtf() : "";
        String specialization = buf.readableBytes() > 0 ? buf.readUtf() : "";
        Map<String, Double> bonus = new LinkedHashMap<>();
        int count = buf.readableBytes() > 0 ? buf.readVarInt() : 0;
        for (int i = 0; i < count; i++) bonus.put(buf.readUtf(), buf.readDouble());
        return new SkillTreeState(path, level, xp, xpToNext, points, unlocked, secretTechniques, equipped,
                aldousStacks, cooldowns, progressionTier, progressionClassId, specialization, bonus);
    }
}
