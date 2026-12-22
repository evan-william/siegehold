package com.rabpitz.classskilltree.data;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CombatAbilityCatalog {
    public enum Aim { SELF, LINE, AIM, ALLY }
    public enum Shape { RING, SEAL, HALO, CRESCENT, CROSS, FISSURE, CROWN, BLADES, PETAL, WINGS, PYLONS, GATE, RAIL, WAVES, GRID }
    public enum Tone {
        GOLD(0xFFCE61), VIOLET(0xB46CFF), ORANGE(0xFF8441), SILVER(0xE2F1FB),
        PINK(0xFF82C2), CYAN(0x54E9FF), GREEN(0x89F365), RED(0xFF4A66);
        public final int rgb;
        Tone(int rgb) { this.rgb = rgb; }
    }

    public record Beat(int tick, String action) {}
    public record Ability(String name, int duration, int cooldown, Aim aim, Shape shape, Tone color, String program,
                          String description, List<Beat> beats, Map<String, List<Integer>> damage) {
        public int ticks() { return duration * 20; }

        public float ratio(String stage, int paid) {
            return damage.get(stage).get(paid) / 100F;
        }

        public boolean tierDamage(String part) {
            return CombatAbilityCatalog.tierDamage(program,part);
        }

        public String timing() {
            String active = program.equals("last_toll") ? duration + "-" + (duration + 6) : Integer.toString(duration);
            String cast = switch (program) {
                case "ranger_signal" -> "1.6s barrage";
                case "ranger_salute" -> "Up to 3.45s salvo";
                case "soul_eater_slash" -> "0.9s cast";
                case "soul_eater_reap" -> "0.6s windup, then a 0.25s dash";
                case "warrior_royal_dive" -> "Up to 3s combo";
                default -> active + "s active";
            };
            return cast + " / " + cooldown + "s base cooldown after the cast";
        }
    }

    private static boolean tierDamage(String program,String part) {
        return switch (program) {
            case "ranger_horizon", "ranger_signal", "ranger_salute", "soul_eater_slash", "soul_eater_reap",
                 "warrior_hunt", "warrior_ordnance", "warrior_magnetic", "warrior_foundry",
                    "warrior_blood_rampage", "warrior_dread_end", "warrior_pirouette" -> true;
            case "warrior_wild" -> part.equals("fenrir");
            default -> false;
        };
    }

    private record Raw(String name, int duration, int cooldown, Aim aim, Shape shape, Tone color, String program,
                       String description, Map<String, List<Integer>> damage) {
        Ability compile(int slot) {
            var beats = new java.util.ArrayList<Beat>();
            for (String token : program.split(",")) {
                int separator = token.indexOf(':');
                if (separator > 0) {
                    int tick = Integer.parseInt(token.substring(0, separator)) * 20;
                    if (tick > duration * 20 || (!beats.isEmpty() && tick <= beats.get(beats.size() - 1).tick()))
                        throw new IllegalStateException("Invalid timing for " + name);
                    beats.add(new Beat(tick, token.substring(separator + 1)));
                } else if (token.equals("dash")) {
                    beats.add(new Beat(0, token));
                }
            }
            if (duration < 1 || duration > 30 || cooldown < 1) throw new IllegalStateException("Invalid ability " + name);
            Map<String, List<Integer>> ratios = damage == null ? Map.of() : Map.copyOf(damage);
            String details = description;
            for (var entry : ratios.entrySet()) {
                if (entry.getValue().size() != 4 || !details.contains("{" + entry.getKey() + "}"))
                    throw new IllegalStateException("Invalid damage levels for " + name);
                details = details.replace("{" + entry.getKey() + "}", String.join("/",
                        entry.getValue().stream().map(String::valueOf).toList()));
            }
            if (!ratios.isEmpty()) {
                details += program.startsWith("ranger_") ? "\nPercentages use Arrow Damage."
                        : "\nPercentages use your Physical Attack Damage.";
                boolean tier = ratios.keySet().stream().anyMatch(part -> tierDamage(program,part));
                if (tier) details += program.equals("warrior_wild")
                        ? " Fenrir damage scales with class tier B/A/S/SS; the pack scales with skill level."
                        : " Values follow class tier B/A/S/SS.";
            }
            else {
                String coefficients = SpecializationDamage.description(program, beats, slot, duration);
                if (!coefficients.isEmpty()) details += "\n" + coefficients;
            }
            return new Ability(name, duration, cooldown, aim, shape, color, program, details, List.copyOf(beats), ratios);
        }
    }

    private record RawCatalog(Map<String, List<Raw>> kits, Set<String> armed) {}
    private static final RawCatalog RAW = load();
    private static final Map<String, List<Ability>> KITS = RAW.kits().entrySet().stream()
            .collect(java.util.stream.Collectors.toUnmodifiableMap(Map.Entry::getKey, e -> {
                if (e.getValue().size() != 3) throw new IllegalStateException("Ability count for " + e.getKey());
                return java.util.stream.IntStream.range(0, 3).mapToObj(i -> e.getValue().get(i).compile(i)).toList();
            }));

    public static String damageUpgrade(Ability ability, int level) {
        if (ability.program().equals("warrior_royal_dive")) {
            int index = level - 1;
            return "Lv." + level + " / Four strikes: " + List.of("first", "second", "third", "main").stream()
                    .map(part -> ability.damage().get(part).get(index) + "%")
                    .collect(java.util.stream.Collectors.joining(", "))
                    + " of Physical Attack Damage. 5s stun. 30s cooldown.";
        }
        if (ability.damage().keySet().stream().allMatch(ability::tierDamage))
            return "Lv." + level + " / Damage follows class tier. This level upgrades visuals and cooldown.";
        return ability.damage().entrySet().stream().sorted(Map.Entry.comparingByKey())
                .filter(entry -> !ability.tierDamage(entry.getKey()))
                .map(entry -> entry.getKey().equals("main") ? entry.getValue().get(level - 1) + "% main hit"
                        : entry.getValue().get(level - 1) + "% " + entry.getKey())
                .collect(java.util.stream.Collectors.joining(", ", "Lv." + level + " / ", " of Physical Attack Damage."));
    }

    private CombatAbilityCatalog() {}

    private static RawCatalog load() {
        var stream = Objects.requireNonNull(CombatAbilityCatalog.class.getResourceAsStream("/assets/classskilltree/combat_abilities.json"));
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, RawCatalog.class);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read combat abilities", e);
        }
    }

    public static List<Ability> kit(String id) { return KITS.getOrDefault(id, List.of()); }
    public static boolean armed(SkillPassive passive) { return passive != null && RAW.armed().contains(passive.title()); }

    public static void validate() {
        CombatChoreography.validate(KITS.keySet());
        SkillEvolution.validate(KITS.keySet());
        for (String id : KITS.keySet()) {
            if (SpecializationData.definition(id) == null) throw new IllegalStateException("Missing specialization " + id);
        }
    }

    public static String preview(String id) {
        return preview(id, slot -> "");
    }

    public static String preview(String id, java.util.function.IntFunction<String> keyBinding) {
        StringBuilder text = new StringBuilder();
        List<Ability> kit = kit(id);
        for (int i = 0; i < kit.size(); i++) {
            Ability ability = kit.get(i);
            text.append("\n\n");
            String key = keyBinding.apply(i);
            if (!key.isEmpty()) text.append(key).append(" - ");
            text.append(ability.name()).append(" (").append(ability.timing()).append(")\n").append(ability.description());
        }
        return text.toString();
    }
}
