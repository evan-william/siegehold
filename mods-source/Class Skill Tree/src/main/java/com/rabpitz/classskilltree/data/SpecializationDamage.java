package com.rabpitz.classskilltree.data;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class SpecializationDamage {
    private record Phase(String label, float factor, boolean finisher) {}

    private static final Set<String> SUPPORT = Set.of("dash", "orders", "heal", "ward", "rally", "cleanse", "haste");

    private SpecializationDamage() {}

    public static float slotFactor(int slot, boolean finisher) {
        return switch (slot) {
            case 0 -> 1.16F;
            case 1 -> 1.10F;
            default -> finisher ? 1.72F : 1.36F;
        };
    }

    public static float actionFactor(String action) {
        return switch (action) {
            case "slam", "guardbreak" -> 1.35F;
            case "pierce", "cleave", "dash_cut", "holy" -> 1.05F;
            case "pull", "shove", "snare" -> .42F;
            default -> .78F;
        };
    }

    static String description(String program, List<CombatAbilityCatalog.Beat> beats, int slot, int duration) {
        var phases = new LinkedHashSet<Phase>();
        for (var beat : beats) {
            if (!SUPPORT.contains(beat.action()))
                phases.add(action(beat.action(), beat.tick() == duration * 20));
        }
        if (beats.isEmpty()) phases.addAll(special(program));
        if (phases.isEmpty()) return "";
        return phases.stream().map(phase -> phase.label + " " + percent(phase.factor * slotFactor(slot, phase.finisher))
                + "%").reduce((left, right) -> left + " / " + right).orElseThrow()
                + " of Skill Power per hit at Lv.1.";
    }

    private static String percent(float ratio) {
        double n = Math.round(ratio * 10000D) / 100D;
        return n == Math.round(n) ? Integer.toString((int) n) : String.format(Locale.ROOT, "%.2f", n);
    }

    private static Phase action(String action, boolean finisher) {
        String label = switch (action) {
            case "cross" -> "Crossing strike";
            case "dash_cut" -> "Dash cut";
            case "guardbreak" -> "Weakening strike";
            case "holy" -> "Holy hit";
            case "petal", "row", "orbit" -> "Sweep";
            default -> Character.toUpperCase(action.charAt(0)) + action.substring(1);
        };
        return new Phase(finisher ? label + " finale" : label, actionFactor(action), finisher);
    }

    private static List<Phase> special(String program) {
        return switch (program) {
            case "holy_fire" -> List.of(new Phase("Burn (minimum 2.5 HP)", .23F, false));
            case "heaven" -> List.of(new Phase("Lightning", .68F, true), new Phase("Lifted target impact", 1.4F, true));
            case "benediction" -> List.of(new Phase("Crescent", .64F, false));
            case "fissures" -> List.of(action("pierce", false), action("slam", true));
            case "petals" -> List.of(action("petal", false), action("slam", true));
            case "clockwork" -> List.of(action("row", false), action("slam", true));
            case "black_mass" -> List.of(action("pull", false));
            case "last_toll" -> List.of(new Phase("Slash reference", .70F, false),
                    new Phase("Extra melee hit damage", .28F, false), new Phase("Fifth hit bonus", .52F, false));
            case "knight_crown" -> List.of(action("cross", false), action("slam", true));
            case "sword_guard" -> List.of(action("cross", false), action("cleave", false), action("cleave", true));
            case "riposte", "weave", "forge" -> List.of(action("cleave", true));
            case "plating", "anchor" -> List.of(action("shove", true));
            case "one_breath", "lights_out" -> List.of(new Phase("Marked target", 1.35F, true));
            case "exit_wound", "ink" -> List.of(action("cleave", true), action("strike", true));
            case "trip", "trip_poison" -> List.of(new Phase("Trap impact", 1, true));
            case "carve", "focus_shot", "duel" -> List.of(new Phase("Selected target", 1.4F, true));
            case "drone" -> List.of(action("shock", false), action("shock", true));
            case "antidote" -> List.of(action("poison", true));
            case "reave", "ledger" -> List.of(action("drain", true));
            case "charge_fire", "charge_kiln" -> List.of(action("burn", false), action("burn", true));
            case "charge_ice" -> List.of(action("chill", false), action("chill", true));
            case "brambles" -> List.of(action("snare", false), action("snare", true));
            case "nodes", "glyphs" -> List.of(action("cross", false), action("cross", true));
            case "prism", "volley", "rail" -> List.of(action("pierce", true));
            case "portal" -> List.of(action("cross", false), action("pierce", true));
            case "blades" -> List.of(action("cross", false), action("cleave", true));
            case "hunger" -> List.of(action("slam", true));
            default -> List.of();
        };
    }
}
