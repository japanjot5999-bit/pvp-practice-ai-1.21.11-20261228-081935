package dev.pvppractice;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Built-in and per-world custom loadouts. Main inventory and equipment are stored separately. */
public final class KitManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int MAIN_INVENTORY_SLOTS = 36;
    private static final Map<String, EquipmentSlot> EQUIPMENT = Map.of(
        "head", EquipmentSlot.HEAD,
        "chest", EquipmentSlot.CHEST,
        "legs", EquipmentSlot.LEGS,
        "feet", EquipmentSlot.FEET,
        "offhand", EquipmentSlot.OFFHAND
    );

    private KitManager() {}

    private static Path file(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("pvppractice").resolve("custom-kits.json");
    }

    public static boolean save(MinecraftServer server, ServerPlayer player, String rawName) {
        String name = rawName.trim();
        if (name.isBlank() || name.length() > 32 || name.contains("/") || name.contains("\\")) return false;
        try {
            Path path = file(server);
            Files.createDirectories(path.getParent());
            JsonObject root = Files.exists(path)
                ? JsonParser.parseString(Files.readString(path)).getAsJsonObject()
                : new JsonObject();

            JsonObject kit = new JsonObject();
            JsonArray inventory = new JsonArray();
            for (int i = 0; i < MAIN_INVENTORY_SLOTS; i++) {
                inventory.add(encodeStack(server, player.getInventory().getItem(i)));
            }
            kit.add("inventory", inventory);

            JsonObject equipment = new JsonObject();
            for (Map.Entry<String, EquipmentSlot> entry : EQUIPMENT.entrySet()) {
                equipment.add(entry.getKey(), encodeStack(server, player.getItemBySlot(entry.getValue())));
            }
            kit.add("equipment", equipment);
            root.add(name.toLowerCase(Locale.ROOT), kit);
            Files.writeString(path, GSON.toJson(root));
            return true;
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.error("Could not save custom kit", e);
            return false;
        }
    }

    public static boolean apply(MinecraftServer server, ServerPlayer player, String rawName) {
        String query = rawName.trim();
        KitCatalog.Kit builtIn = KitCatalog.find(query);
        if (builtIn != null) {
            equipTemplate(player, builtIn);
            return true;
        }
        try {
            Path path = file(server);
            if (!Files.exists(path)) return false;
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            JsonElement found = root.get(query.toLowerCase(Locale.ROOT));
            if (found == null || !found.isJsonObject()) return false;

            JsonObject kit = found.getAsJsonObject();
            clearAll(player);
            JsonArray inventory = kit.getAsJsonArray("inventory");
            if (inventory != null) {
                for (int i = 0; i < Math.min(MAIN_INVENTORY_SLOTS, inventory.size()); i++) {
                    player.getInventory().setItem(i, decodeStack(server, inventory.get(i)));
                }
            }
            JsonObject equipment = kit.has("equipment") && kit.get("equipment").isJsonObject()
                ? kit.getAsJsonObject("equipment") : new JsonObject();
            for (Map.Entry<String, EquipmentSlot> entry : EQUIPMENT.entrySet()) {
                if (equipment.has(entry.getKey())) {
                    player.setItemSlot(entry.getValue(), decodeStack(server, equipment.get(entry.getKey())));
                }
            }
            return true;
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.error("Could not apply custom kit", e);
            return false;
        }
    }

    public static List<String> customNames(MinecraftServer server) {
        try {
            Path path = file(server);
            if (!Files.exists(path)) return List.of();
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            return new ArrayList<>(root.keySet());
        } catch (Exception e) {
            PvPPracticeMod.LOGGER.warn("Could not list custom kits", e);
            return List.of();
        }
    }

    private static JsonElement encodeStack(MinecraftServer server, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return JsonNull.INSTANCE;
        return ItemStack.CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()), stack)
            .result().orElseThrow(() -> new IllegalStateException("Could not encode item stack"));
    }

    private static ItemStack decodeStack(MinecraftServer server, JsonElement element) {
        if (element == null || element.isJsonNull()) return ItemStack.EMPTY;
        return ItemStack.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()), element)
            .resultOrPartial(message -> PvPPracticeMod.LOGGER.warn("Could not decode saved kit item: {}", message))
            .orElse(ItemStack.EMPTY);
    }

    private static void clearAll(ServerPlayer player) {
        player.getInventory().clearContent();
        for (EquipmentSlot slot : EQUIPMENT.values()) player.setItemSlot(slot, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    }

    /** Applies a template plus a named variant, so presets within a family are not identical. */
    public static void equipTemplate(ServerPlayer player, KitCatalog.Kit kit) {
        equipTemplate(player, kit.template(), kit.id());
    }

    public static void equipTemplate(ServerPlayer p, String template) {
        equipTemplate(p, template, template + "_classic");
    }

    public static void equipTemplate(ServerPlayer p, String template, String variantId) {
        clearAll(p);
        String variant = variantId.toLowerCase(Locale.ROOT);
        Tier tier = tierFor(variant);
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(tier.helmet));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(tier.chest));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(tier.legs));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(tier.boots));

        Item sword = tier.sword;
        Item axe = tier.axe;
        p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(sword));
        switch (template) {
            case "sword" -> {
                if (variant.contains("shield")) p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                if (variant.contains("debuff")) {
                    addPotion(p, 4, Potions.WEAKNESS, 8);
                    addPotion(p, 5, Potions.SLOWNESS, 8);
                }
                if (variant.contains("combo")) add(p, 2, Items.ENDER_PEARL, 8);
                if (variant.contains("gapple")) add(p, 3, Items.GOLDEN_APPLE, 32);
            }
            case "axe" -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(axe));
                if (!variant.contains("noshield")) p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                add(p, 0, Items.GOLDEN_APPLE, 8);
            }
            case "crystal" -> {
                add(p, 0, Items.END_CRYSTAL, 64); add(p, 1, Items.OBSIDIAN, 64);
                add(p, 2, Items.TOTEM_OF_UNDYING, variant.contains("nototem") ? 0 : 2);
                add(p, 3, Items.END_CRYSTAL, 64);
                if (variant.contains("anchor")) { add(p, 4, Items.RESPAWN_ANCHOR, 16); add(p, 5, Items.GLOWSTONE, 64); }
                if (variant.contains("obbyless")) p.getInventory().setItem(1, ItemStack.EMPTY);
            }
            case "uhc" -> {
                add(p, 0, Items.GOLDEN_APPLE, variant.contains("gapple") ? 32 : 16);
                if (!variant.contains("norod")) add(p, 3, Items.FISHING_ROD, 1);
                if (!variant.contains("nobuild")) { add(p, 4, Items.WATER_BUCKET, 1); add(p, 5, Items.LAVA_BUCKET, 1); }
                add(p, 1, Items.BOW, 1); add(p, 2, Items.ARROW, 64);
            }
            case "potion" -> {
                addPotion(p, 0, variant.contains("strength") ? Potions.STRONG_STRENGTH : Potions.SWIFTNESS, 8);
                addPotion(p, 1, variant.contains("slow") ? Potions.STRONG_SLOWNESS : Potions.HEALING, 8);
                if (variant.contains("debuff")) addPotion(p, 2, Potions.WEAKNESS, 8);
                else if (variant.contains("strength")) addPotion(p, 2, Potions.STRONG_STRENGTH, 8);
                add(p, 3, Items.ENDER_PEARL, 16); add(p, 4, Items.GOLDEN_CARROT, 64);
                if (variant.contains("archer")) { add(p, 5, Items.BOW, 1); add(p, 6, Items.ARROW, 64); }
            }
            case "smp" -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
                p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(variant.contains("totem") ? Items.TOTEM_OF_UNDYING : Items.SHIELD));
                add(p, 0, Items.ENDER_PEARL, 16); add(p, 1, Items.GOLDEN_APPLE, 16);
                if (variant.contains("bow")) { add(p, 2, Items.BOW, 1); add(p, 3, Items.ARROW, 64); }
                if (variant.contains("crossbow")) add(p, 2, Items.CROSSBOW, 1);
            }
            case "mace" -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.MACE));
                add(p, 0, Items.WIND_CHARGE, 32); add(p, 1, Items.ENDER_PEARL, 16);
                if (variant.contains("shield")) p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                if (variant.contains("clutch") || variant.contains("parkour")) add(p, 2, Items.WATER_BUCKET, 1);
            }
            case "trident" -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
                add(p, 0, Items.WATER_BUCKET, 1); add(p, 1, Items.BOW, 1); add(p, 2, Items.ARROW, 64);
                if (variant.contains("shield")) p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            }
            case "minecart" -> {
                add(p, 0, Items.TNT_MINECART, 16); add(p, 1, Items.RAIL, 64);
                add(p, 2, Items.END_CRYSTAL, 32); add(p, 3, Items.OBSIDIAN, 64);
                if (variant.contains("nototem")) p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                else p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            }
            case "bow" -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(variant.contains("crossbow") ? Items.CROSSBOW : Items.BOW));
                add(p, 0, Items.ARROW, 64); add(p, 1, Items.CROSSBOW, 1);
            }
            case "bedwars" -> {
                add(p, 0, variant.contains("emerald") ? Items.END_STONE : Items.WHITE_WOOL, 64);
                add(p, 1, Items.FIRE_CHARGE, variant.contains("fireball") ? 16 : 4);
                add(p, 2, Items.GOLDEN_APPLE, 8); add(p, 3, Items.IRON_INGOT, 64);
                if (variant.contains("defence")) add(p, 4, Items.OBSIDIAN, 16);
            }
            case "skywars" -> {
                add(p, 0, Items.ENDER_PEARL, 8); add(p, 1, Items.SNOWBALL, 16);
                add(p, 2, Items.GOLDEN_APPLE, 8); add(p, 3, Items.WATER_BUCKET, 1);
            }
            default -> { add(p, 0, Items.GOLDEN_APPLE, 16); add(p, 1, Items.ENDER_PEARL, 8); }
        }

        // Named modifiers make each family preset materially distinct.
        if (variant.contains("gapple")) add(p, 6, Items.GOLDEN_APPLE, 32);
        if (variant.contains("speed") && !template.equals("potion")) addPotion(p, 11, Potions.SWIFTNESS, 4);
        if (variant.contains("pearl")) add(p, 7, Items.ENDER_PEARL, 16);
        if (variant.contains("knockback")) add(p, 8, Items.STICK, 1);
        if (variant.contains("speed")) add(p, 9, Items.SUGAR, 16);
        if (variant.contains("build") || variant.contains("bridge") || variant.contains("rush")) add(p, 10, Items.COBBLESTONE, 64);
        if (variant.contains("defence")) p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        if (variant.contains("nototem")) {
            for (int i = 0; i < MAIN_INVENTORY_SLOTS; i++) if (p.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) p.getInventory().setItem(i, ItemStack.EMPTY);
            if (p.getItemBySlot(EquipmentSlot.OFFHAND).is(Items.TOTEM_OF_UNDYING)) p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
    }

    private static void addPotion(ServerPlayer player, int slot, net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potion, int amount) {
        if (slot < 0 || slot >= MAIN_INVENTORY_SLOTS || amount <= 0) return;
        ItemStack stack = PotionContents.createItemStack(Items.SPLASH_POTION, potion);
        stack.setCount(Math.min(amount, stack.getMaxStackSize()));
        player.getInventory().setItem(slot, stack);
    }

    private static void add(ServerPlayer player, int slot, Item item, int amount) {
        if (amount <= 0 || slot < 0 || slot >= MAIN_INVENTORY_SLOTS) return;
        player.getInventory().setItem(slot, new ItemStack(item, Math.min(amount, item.getDefaultMaxStackSize())));
    }

    private static Tier tierFor(String variant) {
        if (variant.contains("iron") || variant.contains("beginner") || variant.contains("lowgear")) return Tier.IRON;
        if (variant.contains("diamond")) return Tier.DIAMOND;
        return Tier.NETHERITE;
    }

    private record Tier(Item helmet, Item chest, Item legs, Item boots, Item sword, Item axe) {
        private static final Tier IRON = new Tier(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_SWORD, Items.IRON_AXE);
        private static final Tier DIAMOND = new Tier(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_SWORD, Items.DIAMOND_AXE);
        private static final Tier NETHERITE = new Tier(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_SWORD, Items.NETHERITE_AXE);
    }
}
