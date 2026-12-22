package com.rabpitz.classskilltree.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class SkillEvolution {
    public enum Style {
        SANCTIFY("heals allies and grants Resistance"), SKY("hits enemies in the area"),
        SLASH("cuts enemies in front of the impact"), DRAG("damages enemies and pulls in light targets"),
        DREAD("damages and reveals enemies"), BREAK("damages enemies and applies Weakness"),
        GUARD("grants allies Resistance"), CROSS("damages enemies along crossing lanes"),
        GALE("damages enemies and pushes back light targets"), DRAIN("damages enemies and heals you"),
        BOLT("damages enemies in a straight lane"), SNARE("damages and slows enemies"),
        SHOCK("damages and briefly slows enemies"), FIRE("damages and ignites enemies"),
        METEOR("hits and ignites enemies with a meteor"), ICE("damages, chills and slows enemies"),
        VENOM("damages and poisons enemies");

        public final String effect;
        Style(String effect) { this.effect = effect; }
    }

    public record Profile(Style style, String name, int power, float reach) {
        public float multiplier(int paid) {
            return 1F + paid * (power + 2F * (paid - 1)) / 100F;
        }

        public String description(int level) {
            int rank = Math.max(1, Math.min(4, level));
            if (name.equals("Royal Aegis"))
                return "Lv." + rank + " / " + (8 + 2 * rank) + "s / " + new int[]{50,60,75,85}[rank-1]
                        + "% self, " + new int[]{25,30,35,40}[rank-1] + "% other players. 24s cooldown.";
            if (name.equals("Choir of Embers"))
                return "Lv." + rank + " / Seventh strike: " + sevenfoldPercent(rank - 1)
                        + "% damage. Upgrades widen the burn area.";
            if (name.equals("Raven Eclipse"))
                return "Lv." + rank + " / " + (12 + 2 * (rank - 1))
                        + "s stance. Melee hits unleash a slash with a 20% Death Mark chance per enemy. Every fifth hit adds a diving slash.";
            if (name.equals("Crown of Lightning"))
                return "Lv." + rank + " / Judgment: " + (16 + 2 * (rank - 1))
                        + " blocks wide. Lightning targets " + (80 + 5 * (rank - 1))
                        + "% of enemies still inside.";
            if (name.equals("Radiant Horizon"))
                return "Lv." + rank + " / The holy slash travels " + (10 + 2 * (rank - 1))
                        + " blocks. Upgrades widen the slash and increase its damage.";
            int paid = rank - 1;
            return name + " / Lv." + rank + " / " + Math.round(multiplier(paid) * 100)
                    + "% skill power, +" + Math.round(paid * reach * 10) / 10F + " blocks of reach."
                    + (paid >= 2 ? " The finale " : " Starting at Lv.3, the finale ") + style.effect + ".";
        }
    }

    private static final Map<String, List<Profile>> PROFILES = load();

    private SkillEvolution() {}

    private static Map<String, List<Profile>> load() {
        var input = Objects.requireNonNull(SkillEvolution.class.getResourceAsStream(
                "/assets/classskilltree/skill_evolutions.json"));
        try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, new TypeToken<Map<String, List<Profile>>>() {});
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read skill evolutions", error);
        }
    }

    static void validate(Set<String> specializations) {
        if (!PROFILES.keySet().equals(specializations)) throw new IllegalStateException("Incomplete skill evolutions");
        for (var entry : PROFILES.entrySet()) {
            if (entry.getValue().size() != 3) throw new IllegalStateException("Wrong evolution count for " + entry.getKey());
            for (Profile profile : entry.getValue()) {
                if (profile.style == null || profile.name.isBlank() || profile.power < 1 || profile.reach < 0)
                    throw new IllegalStateException("Invalid evolution for " + entry.getKey());
            }
        }
    }

    public static Profile get(String specialization, int slot) { return PROFILES.get(specialization).get(slot); }

    public static int sevenfoldPercent(int paid) { return 777 + 111 * paid; }
}
