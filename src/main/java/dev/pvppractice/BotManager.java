package dev.pvppractice;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class BotManager {
    private static final Map<UUID, BotBrain> BOTS = new ConcurrentHashMap<>();
    private static final AtomicInteger IDS = new AtomicInteger(1);
    private BotManager() {}

    public static boolean spawn(ServerLevel world, ServerPlayer owner, String difficulty, String kitId) {
        if (!BotSettings.maySpawn(countOwned(owner.getUUID()))) return false;
        String mode = difficulty.toLowerCase();
        BotBrain.Tuning tuning = switch (mode) {
            case "easy", "beginner" -> new BotBrain.Tuning(20, 0.43, 0.17, 0.155, 0.20, 0.17, 0.26, 0.20, 0.42, 1.9F);
            case "hard", "advanced" -> new BotBrain.Tuning(7, 0.14, 0.075, 0.205, 0.22, 0.30, 0.42, 0.30, 0.18, 3.8F);
            default -> new BotBrain.Tuning(12, 0.28, 0.11, 0.185, 0.24, 0.24, 0.34, 0.26, 0.29, 2.9F);
        };
        String name = "PvpBot" + IDS.getAndIncrement();
        GameProfile profile = new GameProfile(UUID.randomUUID(), name);
        FakePlayer bot = FakePlayer.get(world, profile);
        bot.setCustomName(Component.literal(name));
        bot.setCustomNameVisible(true);
        bot.setPos(owner.getX() + 2.5, owner.getY(), owner.getZ() + 1.5);
        bot.setYRot(owner.getYRot() + 180.0F);
        bot.setXRot(0.0F);
        bot.setHealth(20.0F);

        boolean loaded = KitManager.apply(world.getServer(), bot, kitId);
        if (!loaded) KitManager.equipTemplate(bot, "sword", "sword_classic");
        world.addNewPlayer(bot);
        BotBrain brain = new BotBrain(world, bot, owner.getUUID(), tuning, kitId);
        BOTS.put(bot.getUUID(), brain);
        return true;
    }

    public static void tick(net.minecraft.server.MinecraftServer server) {
        List<UUID> dead = new ArrayList<>();
        for (var entry : BOTS.entrySet()) {
            BotBrain brain = entry.getValue();
            if (!brain.bot().isAlive() || brain.bot().level() != brain.world()) {
                dead.add(entry.getKey());
                continue;
            }
            brain.tick();
        }
        dead.forEach(BOTS::remove);
    }

    public static int removeOwned(UUID owner) {
        List<UUID> remove = new ArrayList<>();
        for (var entry : BOTS.entrySet()) {
            if (entry.getValue().owner().equals(owner)) {
                entry.getValue().world().removePlayerImmediately(entry.getValue().bot(),
                    net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
                remove.add(entry.getKey());
            }
        }
        remove.forEach(BOTS::remove);
        return remove.size();
    }

    public static int countOwned(UUID owner) {
        return (int) BOTS.values().stream().filter(brain -> brain.owner().equals(owner)).count();
    }
}
