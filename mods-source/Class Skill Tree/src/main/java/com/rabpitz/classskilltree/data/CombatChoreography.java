package com.rabpitz.classskilltree.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CombatChoreography {
    public enum Motif {
        HOLY_ARC, JUDGMENT_BOLT, PYRE, HUNT_SIGNS, DRAGON, RUIN_GATE, EVENT_RIM, SWORD_RAIN,
        SCRIBES, RUNE_WHEEL, SHADOW_LANES, PIROUETTE, SILK_CAGE, TRIP_GRID,

        HALO, CATHEDRAL, SANCTUM, GRAVES, CHAINS, BELLS, HAMMER, 
        FAULTS, CROWN, CRESCENT, MIRRORS, PETALS, WIND, VORTEX, 
        EYE, COINS, FLAGS, LEDGER, CLAWS, JAWS, STAKES, 
        FANGS, TRACKS, WINGS, SCALES, FUSES, CHARGES, PLATES, 
        PISTONS, SCYTHE, TETHER, ECLIPSE, FIST, BARRICADE, SIGHT, 
        RETICLE, HORIZON, STANDARDS, RAIL, BALLISTA, RUNES, PRISM, 
        REFRACTORS, VANE, WIRES, BRAMBLES, CINDERS, KILN, STORMLENS,
        GLACIER, WATERCREST, LANTERNS, ROOTS, TREE, VEINS, LENS, 
        PORTALS, DRONE, BENCH, ASSEMBLY, CIRCUIT, PYLONS, RUNEBLADES, 
        ANVILS, GLYPHS, RIBS, SIGIL, MAW, NEEDLES, SLITS, 
        DOUBLES, SILK, MASKS, INK, VIALS, GEARS,
        JAW_SEAL, BALANCE, FOLDING_LENS, BROKEN_CLOCK, WELD_ARM, SERVICE_STALL,
        COMPRESSION_TUBE, SWITCH_NODES, WEAVE, ANVIL_STACK, TWIN_SEAL,
        SHEATH, SEAM, SHUTTERS, INK_PRINT, STEPPING_STONES, MASK_PROCESSION,
        RIBBON, LOOM, SOUL_KNOTS, SPLIT_MASKS, VENOM_TRAIL, GLASSHOUSE, SENSOR_LINE, CLOCK_TILES, RAVEN_WINGS, DREAD_ARC, DREAD_DIVE, SOLAR_METEOR,
        SPIRIT_WOLF, DRAKE_HEAD, DRAGON_SCORCH, LUNAR_MOON, CROWN_SWORD, CRUSHER_RING, BOLT_FLETCH, ICE_SHARDS,
        LUNAR_SPLIT, DRAKE_BREATH, BLOOD_MOON, BLOOD_ARC, REAVER_ARC, HOLY_STANCE, DRAKE_STANCE,
        BLUE_DRAKE, BLUE_BREATH, HUNT_CHAINS, HUNT_PILLAR, HUNT_BREAK, FENRIR, FROST_TRACK,
        CONTRACT_CHAIN, CONTRACT_CANNON, FUSE_COIL, FLAME_ANVIL, RAM_SPIKES, FOUNDRY_CLOUD,
        SIEGE_PORTCULLIS, SIEGE_BLADE, SILK_ECHO, SILK_VOLLEY, DASH_TRAIL, LUNAR_CUT, PACK_CUT, GRAVE_DUST,
        DEAD_EYE_SIGIL, NAIL_CROSSBOW, FAR_SIGHT_BOLT, SKYLINE_AURA,
        VULNERABLE_SEAL, SIGNAL_BANNER, ECHO_BOW, SALUTE_CANNON,
        SOUL_WISP, SOUL_BLUE_ARC, SOUL_REAP_TRAIL, SOUL_FEAST_MANTLE,
        HORIZON_FIRE_BOLT, HORIZON_CRATER, SALUTE_SHELL, SALUTE_SHRAPNEL, SALUTE_BLAST,
        SIGNAL_BRACKETS, SIGNAL_ARROWS, SKYLINE_SQUARE, SOUL_FEAST_GHOST, SOUL_FEAST_BLADE,
        FEAST_CRESCENT, FEAST_REAP_TRAIL, SOUL_CINDER, RANGER_GLASS_SPARK,
        CROSSWIND_CHEVRON, SLALOM_VANE, DRAFT_LANE, TYPHOON_BANDS,
        BRIAR_SEED, BLOOM_FLOWER, GREENWALK_TRACK, FRONTIER_TREE,
        BRACE_SIGIL, BASTION_RAIL, GATE_PIN_RIG, CONVERGENCE_BALLISTA,
        CONDUIT_ARC, RELAY_HOOP, PRISM_SPLITTER, CELESTIAL_STAR,
        DEBT_STITCH, BREATH_SLIT, EXIT_SHUTTER, LIGHTSOUT_PINS,
        SMOKE_DOUBLE, INK_SWAP_RIG, SHADOW_STONES, PARADE_LANTERN,
        CONTAGION_SPORE, VIPER_POOL, ANTIDOTE_VIAL, VENOM_GREENHOUSE,
        LINK_THREAD, SILK_PEG, CROSSED_WIRE_RIG, CLOCKWORK_GRID,
        CREATURE_ANGEL_WINGS, CREATURE_HALO, CREATURE_SHACKLES, CREATURE_PHYLACTERY,
        CREATURE_GRIMOIRE, CREATURE_REGALIA, CREATURE_EMPOWER, CREATURE_HOST,
        CREATURE_SANCTUARY, CREATURE_VERDICT, CREATURE_SOULFROST, CREATURE_LEGION,
        CREATURE_SIPHON, CREATURE_CATACLYSM, CREATURE_SOUL_EYES, CREATURE_LICH_CLOAK,
        HELLGATE, DEMON_WINGS, DEMON_HORNS, DEMON_TAIL, HELLGATE_FIELD, HELLGATE_METEOR, DAEMON_GAZE, DAEMON_EMBER,
        ROYAL_AEGIS, TYRANT_WINGS, TYRANT_HORNS, TYRANT_TAIL, TYRANT_TALONS, FOUNDRY_REACTOR,
        MAGE_FIRE_CASTER_1, MAGE_FIRE_CASTER_2, MAGE_FIRE_CASTER_3, MAGE_FIRE_BLADE_1, MAGE_FIRE_BLADE_2, MAGE_FIRE_BLADE_3,
        MAGE_ICE_CASTER_1, MAGE_ICE_CASTER_2, MAGE_ICE_CASTER_3, MAGE_ICE_BLADE_1, MAGE_ICE_BLADE_2, MAGE_ICE_BLADE_3,
        MAGE_LIGHTNING_CASTER_1, MAGE_LIGHTNING_CASTER_2, MAGE_LIGHTNING_CASTER_3, MAGE_LIGHTNING_BLADE_1, MAGE_LIGHTNING_BLADE_2, MAGE_LIGHTNING_BLADE_3,
        MAGE_NATURE_CASTER_1, MAGE_NATURE_CASTER_2, MAGE_NATURE_CASTER_3, MAGE_NATURE_BLADE_1, MAGE_NATURE_BLADE_2, MAGE_NATURE_BLADE_3,
        MAGE_BLOOD_CASTER_1, MAGE_BLOOD_CASTER_2, MAGE_BLOOD_CASTER_3, MAGE_BLOOD_BLADE_1, MAGE_BLOOD_BLADE_2, MAGE_BLOOD_BLADE_3,
        MAGE_HOLY_CASTER_1, MAGE_HOLY_CASTER_2, MAGE_HOLY_CASTER_3, MAGE_HOLY_BLADE_1, MAGE_HOLY_BLADE_2, MAGE_HOLY_BLADE_3,
        MAGE_ENDER_CASTER_1, MAGE_ENDER_CASTER_2, MAGE_ENDER_CASTER_3, MAGE_ENDER_BLADE_1, MAGE_ENDER_BLADE_2, MAGE_ENDER_BLADE_3,
        MAGE_EVOCATION_CASTER_1, MAGE_EVOCATION_CASTER_2, MAGE_EVOCATION_CASTER_3, MAGE_EVOCATION_BLADE_1, MAGE_EVOCATION_BLADE_2, MAGE_EVOCATION_BLADE_3,
        MAGE_AQUA_CASTER_1, MAGE_AQUA_CASTER_2, MAGE_AQUA_CASTER_3, MAGE_AQUA_BLADE_1, MAGE_AQUA_BLADE_2, MAGE_AQUA_BLADE_3,
        MAGE_ABYSSAL_CASTER_1, MAGE_ABYSSAL_CASTER_2, MAGE_ABYSSAL_CASTER_3, MAGE_ABYSSAL_BLADE_1, MAGE_ABYSSAL_BLADE_2, MAGE_ABYSSAL_BLADE_3,
        MAGE_ELDRITCH_CASTER_1, MAGE_ELDRITCH_CASTER_2, MAGE_ELDRITCH_CASTER_3, MAGE_ELDRITCH_BLADE_1, MAGE_ELDRITCH_BLADE_2, MAGE_ELDRITCH_BLADE_3,
        MAGE_TECHNOMANCY_CASTER_1, MAGE_TECHNOMANCY_CASTER_2, MAGE_TECHNOMANCY_CASTER_3, MAGE_TECHNOMANCY_BLADE_1, MAGE_TECHNOMANCY_BLADE_2, MAGE_TECHNOMANCY_BLADE_3
    }

    public enum Gesture {
        SPIRAL, LIFT, GATHER, UNFOLD, TENSION, TOLL, FORGE, RUPTURE, DESCEND, SWEEP,
        MIRROR, BLOOM, VORTEX, COUNT, PROCESSION, CHASE, DIVE, FUSE, BURROW, ORCHESTRA,
        ASSEMBLE, ECLIPSE, SIGHT
    }

    public enum Route { SPIRAL, RAKE, FAN, CROSS, INWARD, ORBIT, DESCENT, MIRROR, RING }

    public enum Audio { BELL, THUNDER, CHOIR, WRAITH, CHAIN, ANVIL, QUARRY, BLADE, GLASS, MARCH, CANNON,
        BONE, PACK, DRAKE, POWDER, GEAR, BOW, SPARK, AIR, WOOD, FIRE, WATER, VOID }

    public record Profile(int id, Motif motif, Motion impact, Motion finale, Gesture gesture,
                          Motif accent, Route route, Audio audio) {}

    private static final Map<String, List<Profile>> KITS = load();
    private static final List<Profile> PROFILES = KITS.values().stream().flatMap(List::stream).toList();

    private CombatChoreography() {}

    private static Map<String, List<Profile>> load() {
        var input = Objects.requireNonNull(CombatChoreography.class.getResourceAsStream("/assets/classskilltree/combat_choreography.json"));
        try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            Map<String, List<String>> serialized = new Gson().fromJson(reader, new TypeToken<Map<String, List<String>>>() {}.getType());
            var profiles = new LinkedHashMap<String, List<Profile>>();
            int index = 1;
            for (var entry : serialized.entrySet()) {
                var slots = entry.getValue();
                if (slots.size() != 3) throw new IllegalStateException("Three visual profiles required for " + entry.getKey());
                profiles.put(entry.getKey(), List.of(decode(index++, slots.get(0)), decode(index++, slots.get(1)),
                        decode(index++, slots.get(2))));
            }
            return profiles;
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read specialization choreography", error);
        }
    }

    private static Profile decode(int id, String text) {
        String[] parts = text.split(" ");
        if (parts.length != 7) throw new IllegalStateException("Invalid choreography: " + text);
        Motion hit = Motion.valueOf(parts[1]);
        Motion finale = Motion.valueOf(parts[2]);
        if (hit == Motion.FORM || finale == Motion.FORM) throw new IllegalStateException("Invalid impact motion: " + text);
        return new Profile(id, Motif.valueOf(parts[0]), hit, finale, Gesture.valueOf(parts[3]),
                Motif.valueOf(parts[4]), Route.valueOf(parts[5]), Audio.valueOf(parts[6]));
    }

    static void validate(Set<String> ids) {
        if (!KITS.keySet().equals(ids)) throw new IllegalStateException("Specialization choreography does not cover the combat catalog");
        KITS.forEach((id, profiles) -> {
            if (profiles.stream().map(Profile::motif).distinct().count() != 3)
                throw new IllegalStateException("Specialization repeats a silhouette: " + id);
            if (profiles.stream().map(Profile::route).distinct().count() != 3)
                throw new IllegalStateException("Specialization repeats an accent trajectory: " + id);
        });
        if (PROFILES.stream().map(profile -> List.of(profile.motif(), profile.impact(), profile.finale(), profile.gesture())).distinct().count() != ids.size() * 3L)
            throw new IllegalStateException("Specialization slots must have distinct choreography");
    }

    public static Gesture gesture(int visualId) {
        var profile = visual(visualId);
        return profile == null ? null : profile.gesture();
    }

    public static Profile visual(int visualId) {
        return visualId > 0 && visualId <= PROFILES.size() ? PROFILES.get(visualId - 1) : null;
    }

    public static Profile profile(String id, int slot) {
        return KITS.get(id).get(slot);
    }
}
