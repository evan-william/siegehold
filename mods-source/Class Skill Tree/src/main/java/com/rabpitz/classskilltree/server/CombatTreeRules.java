package com.rabpitz.classskilltree.server;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import net.minecraft.server.level.ServerPlayer;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class CombatTreeRules {
    private record Rule(List<String> cooldowns, List<String> counters, int active) {}
    private static final Set<String> ARMED = SkillTreeDefinitions.PASSIVES.values().stream().filter(CombatAbilityCatalog::armed)
            .map(p -> p.id()).collect(Collectors.toUnmodifiableSet());
    private static final Map<String, Rule> RULES;
    private static final Map<String, String> BY_COOLDOWN = new HashMap<>();
    private static final Map<String, String> BY_COUNTER = new HashMap<>();

    static {
        var resource = CombatTreeRules.class.getResourceAsStream("/assets/classskilltree/combat_tree.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(resource), StandardCharsets.UTF_8)) {
            RULES = new Gson().fromJson(reader, new TypeToken<Map<String, Rule>>() {}.getType());
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Cannot read equipped combat rules", error);
        }
        RULES.forEach((id, rule) -> {
            rule.cooldowns().forEach(key -> BY_COOLDOWN.put(key, id));
            rule.counters().forEach(key -> BY_COUNTER.put(key, id));
        });
    }

    private CombatTreeRules() {}

    public static boolean armable(String id) { return ARMED.contains(id); }

    static void clearCounter(ServerPlayer player, String id) {
        Rule rule = RULES.get(id);
        if (rule != null) for (String counter : rule.counters()) player.getPersistentData().remove(counter);
    }

    static int remaining(ServerPlayer player, String id) {
        if (SkillTreeDefinitions.isManualAbility(id)) return SiegeClassSkills.cooldownTicks(player, id);
        Rule rule = RULES.get(id);
        if (rule == null) return 0;
        int now = (int) Math.min(Integer.MAX_VALUE - 12000L, player.serverLevel().getGameTime());
        int latest = 0;
        for (String key : rule.cooldowns()) {
            int time = player.getPersistentData().getInt(key) - now;
            if (time > 0 && time <= 12000) latest = Math.max(latest, time);
        }
        return latest;
    }

    static int onCooldown(ServerPlayer player, String key, int cooldown) {
        String id = BY_COOLDOWN.get(key);
        if (id == null) return cooldown;
        int duration = activeTicks(id);
        if (id.equals("warrior_castle_rook_passive")) {
            String golem = "warrior_golem_heart_passive";
            String emperor = "warrior_kingdom_emperor_passive";
            boolean twin = CombatAbilities.hasEquipped(player, golem) && CombatAbilities.available(player, golem);
            boolean royal = CombatAbilities.hasEquipped(player, emperor) && CombatAbilities.available(player, emperor);
            duration = castleRookTicks(twin, royal);
        } else if (id.equals("warrior_blazing_lion_passive")) {
            String giant = "warrior_fire_giant_passive";
            if (!CombatAbilities.hasEquipped(player, giant) || !CombatAbilities.available(player, giant))
                duration = 1;
        }
        if (!CombatAbilities.treeTriggered(player, id, duration, cooldown)) return cooldown;
        return cooldown + duration;
    }

    static int activeTicks(String id) { return RULES.get(id).active(); }

    static int castleRookTicks(boolean twin, boolean royal) {
        return (twin ? 60 * 6 : royal ? 40 * 4 : 20 * 6) + 2;
    }

    static void onCounter(ServerPlayer player, String key, int value, int threshold) {
        String id = BY_COUNTER.get(key);
        if (id == null) return;
        CombatAbilities.treeProgress(player, id, value, threshold);
        if (value >= threshold && RULES.get(id).cooldowns().isEmpty())
            CombatAbilities.treeTriggered(player, id, RULES.get(id).active(), 240);
    }

    static void onFeedback(ServerPlayer player, String feedback) {
        CombatAbilities.onTreeFeedback(player, feedback);
    }

    static boolean hasNativeCooldown(String id) {
        Rule rule = RULES.get(id);
        return rule != null && !rule.cooldowns().isEmpty();
    }

    static void setNativeEnd(ServerPlayer player, String id, long readyAt) {
        Rule rule = RULES.get(id);
        if (rule != null && rule.cooldowns().size() == 1)
            player.getPersistentData().putInt(rule.cooldowns().get(0), (int) Math.min(Integer.MAX_VALUE - 12000L, readyAt));
    }
}
