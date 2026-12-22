package com.rabpitz.classprogression.data;

public final class SkillUpgrades {
    public static final String KEY = "specializationUpgrades";
    public static final int SLOTS = 5;
    public static int slots(String specialty) { return specialty.startsWith("creature_") ? 5 : 4; }
    private static final int[] COSTS = {120, 240, 420, 600};
    private static final int NECROMANCER_CAPSTONE = 1 << 8;

    private SkillUpgrades() {}

    public static int level(int packed, int slot) {
        return 1 + ((packed >>> (slot * 2)) & 3);
    }

    public static int level(int packed, int slot, String specialization) {
        return necromancerPassive(slot, specialization) && (packed & NECROMANCER_CAPSTONE) != 0
                ? 5 : level(packed, slot);
    }

    public static int maxLevel(int tierIndex) {
        return Math.max(0, Math.min(4, tierIndex - 1));
    }

    public static int maxLevel(int tierIndex, int slot, String specialization) {
        if ("creature_demon_lord".equals(specialization) && slot == 0) return 0;
        int max = maxLevel(tierIndex);
        return max > 0 && necromancerPassive(slot, specialization) ? max + 1 : max;
    }

    public static int requiredTier(int currentLevel, int slot, String specialization) {
        if ("creature_demon_lord".equals(specialization) && slot == 0) return -1;
        int nextTier = currentLevel + (necromancerPassive(slot, specialization) ? 1 : 2);
        return nextTier < SubclassCatalog.TIERS.size() ? nextTier : -1;
    }

    public static int price(int currentLevel) {
        return COSTS[currentLevel - 1];
    }

    public static int upgrade(int packed, int slot) {
        return packed + (1 << (slot * 2));
    }

    public static int upgrade(int packed, int slot, String specialization) {
        return necromancerPassive(slot, specialization) && level(packed, slot) == 4
                ? packed | NECROMANCER_CAPSTONE : upgrade(packed, slot);
    }

    private static boolean necromancerPassive(int slot, String specialization) {
        return slot == 0 && "necromancer".equals(specialization);
    }
}
