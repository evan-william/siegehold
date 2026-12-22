package com.rabpitz.attributeskilltreeview.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SkillTreeSnapshot {
    public final boolean loaded;
    public final String path;
    public final int level;
    public final int xp;
    public final int xpToNext;
    public final int points;
    public final Set<String> unlocked;
    public final List<String> equippedPassives;
    public final Map<String, Double> stats;
    public final Map<String, Double> tierBonus;
    public final Map<String, Double> specializationBonus;
    public final String specializationTitle;
    public final String specializationDescription;
    public final String progressionTier;
    public final String progressionClassId;
    public final Map<String, String> passiveTitles;

    private SkillTreeSnapshot(boolean loaded, String path, int level, int xp, int xpToNext, int points,
                              Set<String> unlocked, List<String> equippedPassives,
                              Map<String, Double> stats, Map<String, Double> tierBonus,
                              String progressionTier, String progressionClassId,
                              Map<String, String> passiveTitles, Map<String, Double> specializationBonus,
                              String specializationTitle, String specializationDescription) {
        this.loaded = loaded;
        this.path = path;
        this.level = level;
        this.xp = xp;
        this.xpToNext = xpToNext;
        this.points = points;
        this.unlocked = unlocked;
        this.equippedPassives = equippedPassives;
        this.stats = stats;
        this.tierBonus = tierBonus;
        this.progressionTier = progressionTier;
        this.progressionClassId = progressionClassId;
        this.passiveTitles = passiveTitles;
        this.specializationBonus = specializationBonus;
        this.specializationTitle = specializationTitle;
        this.specializationDescription = specializationDescription;
    }

    public static SkillTreeSnapshot empty() {
        return new SkillTreeSnapshot(false, "", 0, 0, 0, 0, Set.of(), List.of(), Map.of(), Map.of(), "D", "", Map.of(), Map.of(), "", "");
    }

    public static void requestRefresh() {
        try {
            Class<?> client = Class.forName("com.rabpitz.classskilltree.client.SkillTreeClient");
            client.getMethod("requestRefresh").invoke(null);
        } catch (ReflectiveOperationException | LinkageError ignored) {
        }
    }

    public static SkillTreeSnapshot read() {
        try {
            Class<?> client = Class.forName("com.rabpitz.classskilltree.client.SkillTreeClient");
            Object state = client.getMethod("snapshot").invoke(null);
            if (state == null) {
                return empty();
            }

            String path = String.valueOf(field(state, "path"));
            int level = ((Number) field(state, "level")).intValue();
            int xp = ((Number) field(state, "xp")).intValue();
            int xpToNext = ((Number) field(state, "xpToNext")).intValue();
            int points = ((Number) field(state, "points")).intValue();
            Set<String> unlocked = strings(field(state, "unlocked"));
            List<String> equipped = new ArrayList<>(strings(field(state, "equippedPassives")));
            Map<String, Double> stats = readStats(path, unlocked);
            String tier = stringField(state, "progressionTier", "D");
            String classId = stringField(state, "progressionClassId", "");
            Map<String, Double> tierBonus = readTierBonus(path, tier, classId);
            tierBonus.forEach((key, value) -> merge(stats, key, value));
            String spec = stringField(state, "specialization", "");
            Map<String, Double> specializationBonus = Map.of();
            String specializationTitle = "";
            String specializationDescription = "";
            if (!spec.isBlank()) {
                specializationBonus = readDoubleMap(field(state, "specializationBonus"));
                Class<?> definitions = Class.forName("com.rabpitz.classskilltree.data.SpecializationData");
                Object def = definitions.getMethod("definition", String.class).invoke(null, spec);
                if (def != null) {
                    specializationTitle = def.getClass().getMethod("title").invoke(def).toString();
                    specializationDescription = def.getClass().getMethod("ability").invoke(def).toString()
                            + " — " + def.getClass().getMethod("description").invoke(def);
                }
            }
            specializationBonus.forEach((key, value) -> merge(stats, key, value));
            if ("creature".equals(path)) {
                if (!spec.isBlank()) {
                    Class<?> creature=Class.forName("com.rabpitz.classskilltree.data.CreatureSkills");
                    try {
                        Object innate=creature.getMethod("basePassive",String.class).invoke(null,spec);
                        if(innate!=null){
                            specializationTitle=innate.getClass().getMethod("title").invoke(innate).toString();
                            specializationDescription=innate.getClass().getMethod("ability").invoke(innate).toString()
                                    +" - "+innate.getClass().getMethod("description").invoke(innate);
                        }
                    } catch(NoSuchMethodException ignored) {
                        // Older Skill Tree builds have no innate-passive lookup.
                    }
                }
                try {
                    readDoubleMap(client.getMethod("creatureStats").invoke(null))
                            .forEach((key, value) -> {
                                if (value == -1D || key.startsWith("daemon_") || key.startsWith("creature_")) stats.put(key, value);
                                else merge(stats, key, value);
                            });
                } catch (NoSuchMethodException ignored) {
                    // Older Skill Tree builds do not have Creature state.
                }
            }
            addEquippedPassiveStats(stats, equipped);
            try {
                stats.putAll(readDoubleMap(client.getMethod("activeCombatStats").invoke(null)));
            } catch (NoSuchMethodException ignored) {
                // Older Class Skill Tree builds do not provide live combat bonuses.
            }
            int aldousStacks = intField(state, "aldousStacks", 0);
            if (equipped.contains("warrior_aldous_passive")) {
                stats.put("aldous_nerf", -0.90D);
                stats.put("damage_stack", (double) aldousStacks);
                stats.put("damage_stack_bonus", aldousStacks * 0.01D);
            }
            Map<String, String> passiveTitles = readPassiveTitles(equipped);

            return new SkillTreeSnapshot(true, path, level, xp, xpToNext, points,
                    Collections.unmodifiableSet(unlocked), Collections.unmodifiableList(equipped),
                    Collections.unmodifiableMap(stats), Collections.unmodifiableMap(tierBonus),
                    tier, classId, Collections.unmodifiableMap(passiveTitles), Map.copyOf(specializationBonus),
                    specializationTitle, specializationDescription);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return empty();
        }
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getField(name);
        return field.get(target);
    }

    private static int intField(Object target, String name, int fallback) {
        try {
            return ((Number) field(target, name)).intValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            return fallback;
        }
    }

    private static String stringField(Object target, String name, String fallback) {
        try {
            Object value = field(target, name);
            return value == null ? fallback : String.valueOf(value);
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            return fallback;
        }
    }

    private static Set<String> strings(Object raw) {
        Set<String> out = new LinkedHashSet<>();
        if (raw instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                out.add(String.valueOf(item));
            }
        }
        return out;
    }

    private static void addEquippedPassiveStats(Map<String, Double> stats, List<String> equipped) {
        for (String id : equipped) {
            switch (id) {
                case "warrior_guardian_wall_passive" -> {
                    merge(stats, "guardian_wall_armor", 0.25D);
                    merge(stats, "guardian_wall_toughness", 0.25D);
                }
                case "warrior_colossus_grip_passive" -> merge(stats, "colossus_attack_speed", -0.75D);
                case "warrior_trollhide_surge_passive" -> merge(stats, "knockback_resist", 0.40D);
                case "warrior_siege_guardian_passive" -> {
                    merge(stats, "siege_health_per_recruit", 1.0D);
                    merge(stats, "siege_speed_per_recruit", -0.003D);
                    merge(stats, "siege_attack_speed_per_recruit", -0.002D);
                }
                case "warrior_kings_anchor_passive" -> {
                    merge(stats, "recruit_strength", 2.0D);
                    merge(stats, "recruit_speed", 1.0D);
                    merge(stats, "recruit_resistance", 1.0D);
                    merge(stats, "anchor_slowness", -2.0D);
                }
                case "warrior_golem_heart_passive" -> {
                    merge(stats, "armor_percent", 1.20D);
                    merge(stats, "max_health_percent", 0.40D);
                    merge(stats, "all_damage", -0.75D);
                    merge(stats, "attack_speed", -0.50D);
                }
                case "warrior_golem_slam_passive" -> merge(stats, "golem_slam", 10.0D);
                case "warrior_blazing_lion_passive" -> merge(stats, "blazing_lion_cooldown", 10.0D);
                case "warrior_fire_giant_passive" -> {
                    merge(stats, "max_health_percent", 0.40D);
                    merge(stats, "all_damage", -0.30D);
                    merge(stats, "fire_resistance", 1.0D);
                    merge(stats, "permanent_slowness", -2.0D);
                }
                case "archer_skirmisher_step_passive" -> merge(stats, "skirmisher_evade_chance", 0.35D);
                case "archer_magic_archer_passive" -> merge(stats, "magic_arrow_interval", 8.0D);
                case "archer_ricochet_shot_passive" -> merge(stats, "ricochet_chance", 0.75D);
                case "archer_scatter_finish_passive" -> merge(stats, "scatter_arrows", 8.0D);
                case "archer_sniper_passive" -> merge(stats, "sniper_per_block", 0.30D);
                case "rogue_shadow_step_passive" -> merge(stats, "evasion", 0.50D);
                case "rogue_glass_cannon_passive" -> {
                    merge(stats, "all_damage", 1.00D);
                    merge(stats, "attack_speed", 0.45D);
                    merge(stats, "max_health_percent", -0.65D);
                }
                case "rogue_kill_all_at_once_passive" -> {
                    merge(stats, "chain_slash_damage", 4.00D);
                    merge(stats, "kill_all_cooldown", 45.0D);
                }
                case "rogue_executor_passive" -> merge(stats, "execute_damage", 9.50D);
                case "rogue_true_assassin_passive" -> {
                    merge(stats, "attack_speed", 0.70D);
                    merge(stats, "all_damage", -0.65D);
                    merge(stats, "max_health_percent", -0.35D);
                    merge(stats, "bleed_chance", 0.10D);
                }
                case "mage_pyroclast_overload_passive" -> {
                    merge(stats, "pyroclast_chains", 10.0D);
                    merge(stats, "pyroclast_cooldown", 90.0D);
                }
                case "mage_cryo_lock_passive" -> {
                    merge(stats, "cryo_slow_level", 3.0D);
                    merge(stats, "cryo_slow_duration", 30.0D);
                    merge(stats, "cryo_lock_cooldown", 45.0D);
                }
                case "mage_storm_conduit_passive" -> {
                    merge(stats, "storm_chain_targets", 5.0D);
                    merge(stats, "storm_stun_duration", 6.0D);
                    merge(stats, "storm_conduit_cooldown", 100.0D);
                }
                case "mage_blood_pact_passive" -> {
                    merge(stats, "lifesteal", 0.35D);
                    merge(stats, "max_health", -8.0D);
                    merge(stats, "armor_percent", -0.25D);
                    merge(stats, "bleed_max_tier", 10.0D);
                    merge(stats, "blood_pact_cooldown", 30.0D);
                }
                case "mage_holy_pulse_passive" -> {
                    merge(stats, "holy_pulse_interval", 2.0D);
                    merge(stats, "holy_pulse_regen", 1.0D);
                }
                case "mage_void_echo_passive" -> merge(stats, "void_echo_damage", 1.25D);
                case "mage_rooted_mana_passive" -> merge(stats, "nature_kill_mana", 10.0D);
                case "mage_evokers_return_passive" -> merge(stats, "evocation_cooldown_refund", 0.75D);
                case "mage_arcane_surge_passive" -> {
                    merge(stats, "arcane_surge_magic_stack", 0.05D);
                    merge(stats, "arcane_surge_normal_stack", 0.01D);
                    merge(stats, "arcane_surge_cooldown", 10.0D);
                }
                case "mage_mana_well_passive" -> {
                    merge(stats, "mana_well_refill", 1.00D);
                    merge(stats, "mana_well_cooldown", 90.0D);
                }
                case "mage_spellguard_passive" -> {
                    merge(stats, "spell_resist", 0.75D);
                    merge(stats, "spellguard_duration", 12.0D);
                    merge(stats, "spellguard_cooldown", 60.0D);
                }
                case "mage_quick_chant_passive" -> {
                    merge(stats, "cast_time_reduction", 0.50D);
                    merge(stats, "max_health_percent", -0.10D);
                    merge(stats, "movement_speed", -0.15D);
                }
                case "mage_elemental_roulette_passive" -> merge(stats, "elemental_roulette_damage", 0.25D);
                case "mage_meteor_memory_passive" -> {
                    merge(stats, "meteor_memory_damage", 1.00D);
                    merge(stats, "meteor_memory_cooldown", 30.0D);
                }
                case "mage_radiant_ward_passive" -> {
                    merge(stats, "radiant_ward_duration", 30.0D);
                    merge(stats, "radiant_ward_cooldown", 120.0D);
                }
                case "mage_chrono_reversal_passive" -> {
                    merge(stats, "time_reversal_seconds", 30.0D);
                    merge(stats, "chrono_reversal_cooldown", 60.0D);
                }
                case "mage_night_witch_passive" -> {
                    merge(stats, "night_ender_damage", 3.50D);
                    merge(stats, "day_ender_damage", -0.75D);
                    merge(stats, "day_magic_damage", -0.15D);
                }
                case "mage_solar_eclipse_passive" -> {
                    merge(stats, "solar_day_fire_holy", 1.00D);
                    merge(stats, "solar_night_ender_blood", 1.00D);
                    merge(stats, "solar_mismatched_magic", -1.00D);
                }
                case "mage_mana_implosion_passive" -> {
                    merge(stats, "mana_implosion_refill", 0.25D);
                    merge(stats, "mana_implosion_cooldown", 30.0D);
                }
                case "mage_abyssal_bargain_passive" -> {
                    merge(stats, "spell_power", 0.50D);
                    merge(stats, "fire_spell_power", 0.50D);
                    merge(stats, "ice_spell_power", 0.50D);
                    merge(stats, "lightning_spell_power", 0.50D);
                    merge(stats, "nature_spell_power", 0.50D);
                    merge(stats, "holy_spell_power", 0.50D);
                    merge(stats, "ender_spell_power", 0.50D);
                    merge(stats, "blood_spell_power", 0.50D);
                    merge(stats, "evocation_spell_power", 0.50D);
                    merge(stats, "max_health_percent", -0.45D);
                    merge(stats, "armor_percent", -0.20D);
                    merge(stats, "movement_speed", -0.15D);
                }
                case "mage_unlawful_art_passive" -> {
                    merge(stats, "max_mana", 2900.0D);
                    merge(stats, "mana_regen", 1000.0D);
                    merge(stats, "cast_time_reduction", 0.90D);
                    merge(stats, "spell_power", -0.80D);
                    merge(stats, "fire_spell_power", -0.80D);
                    merge(stats, "ice_spell_power", -0.80D);
                    merge(stats, "lightning_spell_power", -0.80D);
                    merge(stats, "nature_spell_power", -0.80D);
                    merge(stats, "holy_spell_power", -0.80D);
                    merge(stats, "ender_spell_power", -0.80D);
                    merge(stats, "blood_spell_power", -0.80D);
                    merge(stats, "evocation_spell_power", -0.80D);
                }
                case "mage_phoenix_master_passive" -> {
                    merge(stats, "phoenix_fire_casts", 10.0D);
                    merge(stats, "phoenix_damage", 15.00D);
                    merge(stats, "phoenix_cooldown", 75.0D);
                }
                case "mage_dire_wolf_passive" -> {
                    merge(stats, "dire_wolf_lightning_casts", 10.0D);
                    merge(stats, "dire_wolf_damage", 15.00D);
                    merge(stats, "dire_wolf_cooldown", 75.0D);
                }
                case "mage_grimoire_aegis_passive" -> {
                    merge(stats, "grimoire_bookshelves", 3.0D);
                    merge(stats, "grimoire_duration", 30.0D);
                    merge(stats, "grimoire_cooldown", 75.0D);
                }
                case "mage_grand_archivum_passive" -> {
                    merge(stats, "grand_archivum_magic_damage", 2.00D);
                    merge(stats, "grand_archivum_mana_regen", 1.00D);
                    merge(stats, "grand_archivum_duration", 30.0D);
                    merge(stats, "grand_archivum_cooldown", 120.0D);
                }
                default -> {
                }
            }
        }
    }

    private static void merge(Map<String, Double> stats, String key, double value) {
        if (Math.abs(value) > 0.0001D) {
            stats.merge(key, value, Double::sum);
        }
    }

    private static Map<String, Double> readStats(String path, Set<String> unlocked) throws ReflectiveOperationException {
        Class<?> definitions = Class.forName("com.rabpitz.classskilltree.data.SkillTreeDefinitions");
        Method totalStats = definitions.getMethod("totalStats", String.class, Iterable.class);
        Object result = totalStats.invoke(null, path, unlocked);
        return readDoubleMap(result);
    }

    private static Map<String, Double> readTierBonus(String path, String tier, String classId) {
        try {
            Class<?> definitions = Class.forName("com.rabpitz.classskilltree.data.SkillTreeDefinitions");
            Method tierBonus = definitions.getMethod("tierBonus", String.class, String.class, String.class);
            return readDoubleMap(tierBonus.invoke(null, path, tier, classId));
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return Map.of();
        }
    }

    private static Map<String, Double> readDoubleMap(Object result) {
        Map<String, Double> out = new LinkedHashMap<>();
        if (result instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    continue;
                }
                double value = ((Number) entry.getValue()).doubleValue();
                if (Math.abs(value) > 0.0001D) {
                    String key = normalizeStatKey(String.valueOf(entry.getKey()));
                    out.merge(key, value, Double::sum);
                }
            }
        }
        return out;
    }

    private static String normalizeStatKey(String key) {
        if ("life_steal".equals(key)) {
            return "lifesteal";
        }
        return key;
    }

    private static Map<String, String> readPassiveTitles(List<String> equipped) throws ReflectiveOperationException {
        Class<?> definitions = Class.forName("com.rabpitz.classskilltree.data.SkillTreeDefinitions");
        Method passive = definitions.getMethod("passive", String.class);
        Map<String, String> out = new LinkedHashMap<>();
        for (String id : equipped) {
            Object optional = passive.invoke(null, id);
            if (optional instanceof Optional<?> opt && opt.isPresent()) {
                Object record = opt.get();
                try {
                    out.put(id, String.valueOf(record.getClass().getMethod("title").invoke(record)));
                } catch (ReflectiveOperationException ignored) {
                    out.put(id, cleanId(id));
                }
            } else {
                out.put(id, cleanId(id));
            }
        }
        return out;
    }

    public static String cleanId(String id) {
        String[] parts = id.replace("_passive", "").split("_");
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}
