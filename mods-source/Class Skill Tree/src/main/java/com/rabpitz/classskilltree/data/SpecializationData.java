package com.rabpitz.classskilltree.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public final class SpecializationData {
    public record Definition(String title, String ability, String description, Map<String, Double> stats) {}

    private static final Map<String, Definition> DEFINITIONS = load();
    private static final Map<String, List<Map<String, Double>>> BONUSES = buildBonuses();

    private SpecializationData() {}

    private static Map<String, Definition> load() {
        try (InputStream stream = SpecializationData.class.getResourceAsStream("/assets/classskilltree/specializations.json")) {
            if (stream == null) throw new IllegalStateException("Missing PVE specialization definitions");
            return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8),
                    new TypeToken<Map<String, Definition>>() {}.getType());
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read PVE specialization definitions", error);
        }
    }

    private static Map<String, List<Map<String, Double>>> buildBonuses() {
        Map<String, List<Map<String, Double>>> result = new LinkedHashMap<>();
        DEFINITIONS.forEach((id, definition) -> result.put(id, IntStream.rangeClosed(1, 7).mapToObj(rank -> {
            if (id.equals("great_knight")) {
                int tier = Math.min(rank - 1, 3);
                return Map.of("melee_damage", new double[]{.10,.14,.20,.38}[tier],
                        "movement_speed", new double[]{.12,.18,.24,.40}[tier], "armor", new double[]{4,8,16,30}[tier]);
            }
            Map<String, Double> bonuses = new LinkedHashMap<>();
            definition.stats().forEach((key, number) -> bonuses.put(key, number * rank));
            return Map.copyOf(bonuses);
        }).toList()));
        return Map.copyOf(result);
    }

    public static Definition definition(String id) {
        return DEFINITIONS.get(id);
    }

    public static Map<String, Double> bonuses(String id, int rank) {
        List<Map<String, Double>> values = BONUSES.get(id);
        return values == null || rank < 1 || rank > values.size() ? Map.of() : values.get(rank - 1);
    }
}
