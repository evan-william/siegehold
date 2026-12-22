package com.rabpitz.classprogression.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ClassProgressionData {
    public int schemaVersion = 1;
    public String defaultKey = "L";
    public Map<String, Integer> costs;
    public String startingTier = "D";
    public List<String> paths = new ArrayList<>();
    public List<ClassEntry> classes = new ArrayList<>();
}
