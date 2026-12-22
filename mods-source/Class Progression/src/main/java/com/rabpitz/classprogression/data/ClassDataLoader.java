package com.rabpitz.classprogression.data;

import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

public final class ClassDataLoader {
    private static final Gson GSON = new Gson();
    private static ClassProgressionData cached;

    private ClassDataLoader() {
    }

    public static ClassProgressionData get() {
        if (cached == null) {
            cached = load();
        }
        return cached;
    }

    public static void clearCache() {
        cached = null;
    }

    public static List<ClassEntry> filter(String path, String tier) {
        return get().classes.stream()
                .filter(entry -> entry.path.equalsIgnoreCase(path))
                .filter(entry -> entry.tier.equalsIgnoreCase(tier))
                .collect(Collectors.toList());
    }

    public static Optional<ClassEntry> random(String path, String tier) {
        List<ClassEntry> entries = filter(path, tier);
        if (entries.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(entries.get(new Random().nextInt(entries.size())));
    }

    private static ClassProgressionData load() {
        try (InputStream stream = ClassDataLoader.class.getClassLoader()
                .getResourceAsStream("assets/classprogression/class_progression/classes.json")) {
            if (stream != null) {
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    ClassProgressionData data = sanitize(GSON.fromJson(reader, ClassProgressionData.class));
                    if (data != null) {
                        return data;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        ClassProgressionData fallback = new ClassProgressionData();
        fallback.paths = new ArrayList<>(List.of("warrior", "archer", "mage", "rogue"));
        fallback.classes = fallback.paths.stream().map(path -> {
            ClassEntry entry = new ClassEntry();
            entry.id = path;
            entry.name = path.substring(0, 1).toUpperCase(Locale.ROOT) + path.substring(1);
            entry.path = path;
            entry.tier = "D";
            entry.function = "rb:classes/get_" + path;
            return entry;
        }).collect(Collectors.toList());
        return fallback;
    }

    private static ClassProgressionData sanitize(ClassProgressionData data) {
        if (data == null) {
            return null;
        }
        if (data.paths == null) {
            data.paths = new ArrayList<>(List.of("warrior", "archer", "mage", "rogue"));
        }
        if (data.classes == null) {
            data.classes = new ArrayList<>();
        }
        return data;
    }
}
