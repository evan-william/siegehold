package com.rabpitz.classskilltree.data;

import java.util.List;
import java.util.Map;

public record SkillNode(
        String id,
        String path,
        String title,
        String description,
        String icon,
        int cost,
        int x,
        int y,
        List<String> parents,
        Map<String, Double> stats
) {
    public boolean isRoot() {
        return parents.isEmpty();
    }

    public double stat(String key) {
        return stats.getOrDefault(key, 0.0D);
    }
}
