package dev.pvppractice;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The 256 toggleable behavior modifiers and their per-world enabled/disabled state. */
public final class BotFeatureCatalog {
    public record Feature(String id, String group, String description, double power, @SerializedName("default_enabled") boolean defaultEnabled) {}
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Feature> ALL = new ArrayList<>();
    private static final Map<String, Feature> BY_ID = new HashMap<>();
    private static final Set<String> DISABLED = new HashSet<>();
    private static Path configFile;

    private BotFeatureCatalog() {}

    public static void load() {
        try (var in = PvPPracticeMod.class.getResourceAsStream("/bot_features.json")) {
            if (in == null) throw new IllegalStateException("bot_features.json missing");
            Type type = new TypeToken<List<Feature>>() {}.getType();
            List<Feature> parsed = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), type);
            ALL.clear();
            BY_ID.clear();
            DISABLED.clear();
            for (Feature feature : parsed) {
                ALL.add(feature);
                BY_ID.put(feature.id(), feature);
                if (!feature.defaultEnabled()) DISABLED.add(feature.id());
            }
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.error("Unable to load bot feature catalog", e);
        }
    }

    public static void configureWorld(Path worldRoot) {
        configFile = worldRoot.resolve("pvppractice").resolve("disabled-bot-features.json");
        DISABLED.clear();
        for (Feature feature : ALL) if (!feature.defaultEnabled()) DISABLED.add(feature.id());
        try {
            if (!Files.exists(configFile)) return;
            List<String> saved = GSON.fromJson(Files.readString(configFile), new TypeToken<List<String>>() {}.getType());
            if (saved != null) {
                DISABLED.clear();
                for (String id : saved) if (BY_ID.containsKey(id)) DISABLED.add(id);
            }
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.warn("Could not load saved bot feature toggles", e);
        }
    }

    private static void saveState() {
        if (configFile == null) return;
        try {
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, GSON.toJson(DISABLED.stream().sorted().toList()));
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.warn("Could not save bot feature toggles", e);
        }
    }

    public static List<Feature> all() { return List.copyOf(ALL); }
    public static boolean exists(String id) { return BY_ID.containsKey(id); }
    public static int enabledCount() { return ALL.size() - DISABLED.size(); }
    public static void setEnabled(String id, boolean enabled) {
        if (enabled) DISABLED.remove(id);
        else DISABLED.add(id);
        saveState();
    }
    public static boolean enabled(String id) { return !DISABLED.contains(id); }

    /** Aggregate modifier intensity for a behavior domain. */
    public static double groupPower(String group) {
        double total = 0;
        for (Feature feature : ALL) {
            if (feature.group().equals(group) && enabled(feature.id())) total += feature.power();
        }
        return total;
    }
}
