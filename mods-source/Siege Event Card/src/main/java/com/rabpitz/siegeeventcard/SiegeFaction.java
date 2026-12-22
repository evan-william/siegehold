package com.rabpitz.siegeeventcard;

import java.util.Arrays;

public enum SiegeFaction {
    WARBRAND(1, "Warbrand", "General Warbrand"),
    DYNASTY(2, "Dynasty", "Dynasty Commander"),
    PIRATE(4, "Pirate Armada", "Pirate Commander"),
    HEXBOUND(5, "Hexbound", "Hexbound Archon"),
    DRAGON(6, "Dragon Marshal", "Dragon Marshal");

    private final int id;
    private final String displayName;
    private final String commanderName;

    SiegeFaction(int id, String displayName, String commanderName) {
        this.id = id;
        this.displayName = displayName;
        this.commanderName = commanderName;
    }

    public int id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String commanderName() {
        return commanderName;
    }

    public String commandName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public static SiegeFaction byId(int id) {
        return Arrays.stream(values()).filter(faction -> faction.id == id).findFirst().orElse(null);
    }

    public static SiegeFaction byName(String name) {
        if (name == null) return null;
        String clean = name.trim().replace('-', '_').replace(' ', '_');
        return Arrays.stream(values()).filter(faction -> faction.name().equalsIgnoreCase(clean)
                || faction.commandName().equalsIgnoreCase(clean)).findFirst().orElse(null);
    }
}
