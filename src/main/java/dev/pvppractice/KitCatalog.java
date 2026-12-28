package dev.pvppractice;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class KitCatalog {
    public record Kit(String id, String name, String family, String template, String description) {}
    private static final List<Kit> ALL = new ArrayList<>();
    private KitCatalog() {}
    public static void load() {
        try (var in = PvPPracticeMod.class.getResourceAsStream("/kits.json")) {
            if (in == null) throw new IllegalStateException("kits.json missing");
            Type type = new TypeToken<List<Kit>>(){}.getType();
            ALL.clear(); ALL.addAll(new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), type));
        } catch (Exception e) { PvPPracticeMod.LOGGER.error("Unable to load kit catalog", e); }
    }
    public static List<Kit> all() { return List.copyOf(ALL); }
    public static Kit find(String idOrName) {
        String q=idOrName.toLowerCase();
        return ALL.stream().filter(k -> k.id().equalsIgnoreCase(q) || k.name().equalsIgnoreCase(idOrName)).findFirst().orElse(null);
    }
}
