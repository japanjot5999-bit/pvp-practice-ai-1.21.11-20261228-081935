package dev.pvppractice;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.nio.file.Path;

/** Per-world bot spawn settings. A limit of zero means unlimited. */
public final class BotSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path settingsPath;
    private static int maxBotsPerPlayer = 0;
    private BotSettings() {}

    private record Settings(@SerializedName("max_bots_per_player") int maxBotsPerPlayer) {}

    public static void configureWorld(Path root) {
        settingsPath = root.resolve("pvppractice").resolve("settings.json");
        maxBotsPerPlayer = 0;
        try {
            if (!Files.exists(settingsPath)) { save(); return; }
            Settings saved = GSON.fromJson(Files.readString(settingsPath), Settings.class);
            if (saved != null) maxBotsPerPlayer = Math.max(0, saved.maxBotsPerPlayer());
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.warn("Could not load bot settings; defaulting to unlimited.", e);
            maxBotsPerPlayer = 0;
        }
    }

    public static int maxBotsPerPlayer() { return maxBotsPerPlayer; }
    public static boolean unlimited() { return maxBotsPerPlayer == 0; }
    public static boolean maySpawn(int currentOwned) {
        return unlimited() || currentOwned < maxBotsPerPlayer;
    }
    public static void setMaxBotsPerPlayer(int value) {
        maxBotsPerPlayer = Math.max(0, value);
        save();
    }
    public static void save() {
        if (settingsPath == null) return;
        try {
            Files.createDirectories(settingsPath.getParent());
            Files.writeString(settingsPath, GSON.toJson(new Settings(maxBotsPerPlayer)));
        } catch (Exception e) { PvPPracticeMod.LOGGER.warn("Could not save bot settings.", e); }
    }
}
