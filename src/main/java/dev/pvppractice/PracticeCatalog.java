package dev.pvppractice;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Data-driven arena, drill, mode and mutator catalogs. */
public final class PracticeCatalog {
    public record Platform(String id, String name, String theme, String layout, String difficulty, String description) {}
    public record Drill(String id, String name, String category, String objective, String description, @SerializedName("duration_seconds") int durationSeconds) {}
    public record Mode(String id, String name, String category, String description) {}
    public record Mutator(String id, String name, String category, String description, @SerializedName("default_enabled") boolean defaultEnabled) {}
    private static final Gson GSON = new Gson();
    private static final List<Platform> PLATFORMS = new ArrayList<>();
    private static final List<Drill> DRILLS = new ArrayList<>();
    private static final List<Mode> MODES = new ArrayList<>();
    private static final List<Mutator> MUTATORS = new ArrayList<>();
    private PracticeCatalog() {}

    public static void load() {
        loadList("/arenas.json", new TypeToken<List<Platform>>(){}.getType(), PLATFORMS);
        loadList("/drills.json", new TypeToken<List<Drill>>(){}.getType(), DRILLS);
        loadList("/modes.json", new TypeToken<List<Mode>>(){}.getType(), MODES);
        loadList("/mutators.json", new TypeToken<List<Mutator>>(){}.getType(), MUTATORS);
    }

    private static <T> void loadList(String resource, Type type, List<T> target) {
        try (var in = PvPPracticeMod.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException(resource + " missing");
            List<T> parsed = GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), type);
            target.clear();
            if (parsed != null) target.addAll(parsed);
        } catch (Exception e) { PvPPracticeMod.LOGGER.error("Unable to load catalog {}", resource, e); }
    }

    public static List<Platform> platforms() { return List.copyOf(PLATFORMS); }
    public static List<Drill> drills() { return List.copyOf(DRILLS); }
    public static List<Mode> modes() { return List.copyOf(MODES); }
    public static List<Mutator> mutators() { return List.copyOf(MUTATORS); }
    public static Platform platform(String id) { return PLATFORMS.stream().filter(x -> x.id().equalsIgnoreCase(id)).findFirst().orElse(null); }
    public static Drill drill(String id) { return DRILLS.stream().filter(x -> x.id().equalsIgnoreCase(id)).findFirst().orElse(null); }
    public static Mode mode(String id) { return MODES.stream().filter(x -> x.id().equalsIgnoreCase(id)).findFirst().orElse(null); }
    public static Mutator mutator(String id) { return MUTATORS.stream().filter(x -> x.id().equalsIgnoreCase(id)).findFirst().orElse(null); }
}
