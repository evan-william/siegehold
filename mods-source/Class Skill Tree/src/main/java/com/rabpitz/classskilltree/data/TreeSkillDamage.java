package com.rabpitz.classskilltree.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

public final class TreeSkillDamage {
    public static final int THORNS = 4;
    public static final int FIRE_THORNS = 7;
    public static final int GOLEM_SLAM = 3;
    public static final int GOLEM_VOW = 200;
    public static final int GOLEM_VOW_LINK = 500;
    public static final int HEAVEN = 600;
    public static final int MUSOU = 9999;
    public static final int IMPLOSION = 5;
    public static final int BLINK = 200;
    public static final int DAZZLE = 700;

    private static final Pattern TOKEN = Pattern.compile("\\{([A-Z_]+)}");
    private static final Map<String, Integer> VALUES = Map.of("THORNS", THORNS, "FIRE_THORNS", FIRE_THORNS,
            "GOLEM_SLAM", GOLEM_SLAM, "GOLEM_VOW", GOLEM_VOW, "GOLEM_VOW_LINK", GOLEM_VOW_LINK,
            "HEAVEN", HEAVEN, "MUSOU", MUSOU, "IMPLOSION", IMPLOSION, "BLINK", BLINK, "DAZZLE", DAZZLE);
    private static final Map<String, String> NOTES = load();

    private TreeSkillDamage() {}

    private static Map<String, String> load() {
        var stream = Objects.requireNonNull(TreeSkillDamage.class.getResourceAsStream(
                "/assets/classskilltree/skill_tree_damage.json"));
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            Map<String, String> raw = new Gson().fromJson(reader, new TypeToken<Map<String, String>>() {}.getType());
            Map<String, String> notes = new LinkedHashMap<>();
            for (var entry : raw.entrySet()) {
                var matcher = TOKEN.matcher(entry.getValue());
                String detail = matcher.replaceAll(token -> {
                    Integer value = VALUES.get(token.group(1));
                    if (value == null) throw new IllegalStateException("Unknown damage token " + token.group());
                    return value.toString();
                });
                if (detail.isBlank()) throw new IllegalStateException("Empty damage note " + entry.getKey());
                notes.put(entry.getKey(), detail);
            }
            return Map.copyOf(notes);
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Cannot load Skill Tree damage notes", error);
        }
    }

    public static Set<String> keys() { return NOTES.keySet(); }
    public static String note(String id) { return NOTES.getOrDefault(id, ""); }

    public static String append(String id, String description) {
        String note = note(id);
        return note.isEmpty() ? description : description + "\nDamage - " + note;
    }

    public static float scaled(float base, int percent, float floor) {
        return Math.max(floor, base * (percent / 100F));
    }
}
