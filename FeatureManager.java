package dev.aivisyals.client;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class FeatureManager {
    private static final Map<String, Boolean> STATES = new LinkedHashMap<>();
    private static final List<Feature> FEATURES = new ArrayList<>();
    private static final Path FILE = Path.of("config", "ai-visyals.properties");
    private FeatureManager() {}

    public static void register(Feature f) { FEATURES.add(f); STATES.put(f.id(), false); }
    public static List<Feature> all() { return Collections.unmodifiableList(FEATURES); }
    public static List<Feature> of(Feature.Category category) { return FEATURES.stream().filter(f -> f.category() == category).toList(); }
    public static boolean enabled(String id) { return STATES.getOrDefault(id, false); }
    public static void toggle(String id) { set(id, !enabled(id)); }
    public static void set(String id, boolean value) { if (STATES.containsKey(id)) { STATES.put(id, value); save(); } }
    public static long enabledCount() { return STATES.values().stream().filter(Boolean::booleanValue).count(); }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(FILE)) { p.load(r); }
            STATES.replaceAll((k, v) -> Boolean.parseBoolean(p.getProperty(k, "false")));
        } catch (Exception e) { System.err.println("[AI-Visyals] Config load failed: " + e.getMessage()); }
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Properties p = new Properties(); STATES.forEach((k,v) -> p.setProperty(k, Boolean.toString(v)));
            try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "AI-Visyals feature states"); }
        } catch (Exception e) { System.err.println("[AI-Visyals] Config save failed: " + e.getMessage()); }
    }
}
