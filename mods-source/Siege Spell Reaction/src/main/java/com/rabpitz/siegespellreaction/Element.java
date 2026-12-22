package com.rabpitz.siegespellreaction;

import java.util.Locale;

public enum Element {
    FIRE("fire", "flame", "pyro", "scorch", "infernal", "magma", "hell"),
    CRYO("ice", "frost", "cryo", "snow", "freeze", "frozen"),
    LIGHTNING("lightning", "thunder", "storm", "volt", "electric", "shock"),
    NATURE("nature", "poison", "acid", "root", "vine", "briar", "thorn", "bloom"),
    BLOOD("blood", "hemorrhage", "crimson"),
    HOLY("holy", "divine", "solar", "sun", "radiant", "heal"),
    ENDER("ender", "void", "rift", "phase", "portal"),
    AQUA("aqua", "water", "ocean", "tidal", "flood", "coral", "drown"),
    ABYSSAL("abyss", "abyssal", "depth", "kraken", "gravity", "singularity"),
    ELDRITCH("eldritch", "sculk", "sonic", "horror", "mind"),
    TECHNOMANCY("techno", "laser", "atomic", "emp", "software", "hardware", "circuit", "orbital", "missile");

    private static final Element[] MATCH_ORDER = values();
    private final String[] keywords;

    Element(String... keywords) {
        this.keywords = keywords;
    }

    public static Element fromText(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String normalized = text.toLowerCase(Locale.ROOT);
        for (Element element : MATCH_ORDER) {
            for (String keyword : element.keywords) {
                if (normalized.contains(keyword)) {
                    return element;
                }
            }
        }
        return null;
    }
}
