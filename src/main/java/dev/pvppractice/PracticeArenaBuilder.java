package dev.pvppractice;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/** Incremental generator for 128 themed training platforms plus the central hub. */
public final class PracticeArenaBuilder {
    public static final int FLOOR_Y = 120;
    private static final Deque<Placement> QUEUE = new ArrayDeque<>();
    private static ServerLevel activeWorld;
    private static MinecraftServer activeServer;
    private static Path marker;
    private static boolean running = false;
    private static final Map<String, BlockPos> LOCATIONS = new LinkedHashMap<>();
    private PracticeArenaBuilder() {}

    private static void ensureLocations() {
        if (!LOCATIONS.isEmpty()) return;
        int index = 0;
        for (PracticeCatalog.Platform platform : PracticeCatalog.platforms()) {
            int x, z;
            if (index == 0 || platform.id().equalsIgnoreCase("hub")) { x = 0; z = 0; }
            else {
                int slot = index - 1;
                int col = slot % 16;
                int row = slot / 16;
                x = (col - 7) * 52;
                z = (row - 3) * 52;
                if (x == 0 && z == 0) { x += 26; z += 26; }
            }
            LOCATIONS.put(platform.id().toLowerCase(), new BlockPos(x, FLOOR_Y, z));
            index++;
        }
    }

    public static BlockPos destination(String name) { ensureLocations(); return LOCATIONS.get(name.toLowerCase()); }

    public static void begin(MinecraftServer server, ServerLevel world, Path markerPath) {
        if (running) return;
        ensureLocations();
        activeServer = server; activeWorld = world; marker = markerPath; QUEUE.clear();
        for (PracticeCatalog.Platform platform : PracticeCatalog.platforms()) {
            BlockPos center = LOCATIONS.get(platform.id().toLowerCase());
            if (center == null) continue;
            BlockState[] palette = palette(platform.theme());
            int radius = platform.id().equalsIgnoreCase("hub") ? 20 : 11;
            buildPad(center, radius, palette[0], palette[1], platform.id().equalsIgnoreCase("hub"), platform.layout());
        }
        running = true;
        PvPPracticeMod.LOGGER.info("Queued {} block placements for {} practice platforms.", QUEUE.size(), PracticeCatalog.platforms().size());
    }

    private static BlockState[] palette(String theme) {
        return switch (theme.toLowerCase()) {
            case "obsidian" -> new BlockState[]{Blocks.OBSIDIAN.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState()};
            case "desert" -> new BlockState[]{Blocks.SANDSTONE.defaultBlockState(), Blocks.ORANGE_TERRACOTTA.defaultBlockState()};
            case "ice" -> new BlockState[]{Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState()};
            case "ocean" -> new BlockState[]{Blocks.PRISMARINE_BRICKS.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState()};
            case "nether" -> new BlockState[]{Blocks.BLACKSTONE.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState()};
            case "crimson" -> new BlockState[]{Blocks.CRIMSON_PLANKS.defaultBlockState(), Blocks.NETHER_WART_BLOCK.defaultBlockState()};
            case "warped" -> new BlockState[]{Blocks.WARPED_PLANKS.defaultBlockState(), Blocks.WARPED_WART_BLOCK.defaultBlockState()};
            case "end" -> new BlockState[]{Blocks.END_STONE_BRICKS.defaultBlockState(), Blocks.PURPUR_BLOCK.defaultBlockState()};
            case "amethyst" -> new BlockState[]{Blocks.CALCITE.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState()};
            case "copper" -> new BlockState[]{Blocks.CUT_COPPER.defaultBlockState(), Blocks.LIGHTNING_ROD.defaultBlockState()};
            case "moss" -> new BlockState[]{Blocks.MOSS_BLOCK.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState()};
            case "cherry" -> new BlockState[]{Blocks.CHERRY_PLANKS.defaultBlockState(), Blocks.PINK_CONCRETE.defaultBlockState()};
            case "deepdark" -> new BlockState[]{Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.SCULK.defaultBlockState()};
            case "quartz" -> new BlockState[]{Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState()};
            case "mud" -> new BlockState[]{Blocks.MUD_BRICKS.defaultBlockState(), Blocks.PACKED_MUD.defaultBlockState()};
            default -> new BlockState[]{Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState()};
        };
    }

    private static void buildPad(BlockPos center, int radius, BlockState floor, BlockState accent, boolean hub, String layout) {
        String shape = layout == null ? "square" : layout.toLowerCase();
        for (int dx=-radius; dx<=radius; dx++) for (int dz=-radius; dz<=radius; dz++) {
            boolean edge = Math.abs(dx)==radius || Math.abs(dz)==radius;
            if (shape.equals("circle") && dx*dx + dz*dz > radius*radius) continue;
            if (shape.equals("ring") && Math.abs(dx)<radius/3 && Math.abs(dz)<radius/3) continue;
            if (shape.equals("islands") && Math.abs(dx)>4 && Math.abs(dz)>4) continue;
            if (shape.equals("parkour") && Math.abs(dx)>4 && Math.abs(dz)>4 && ((dx+dz)&3)!=0) continue;
            if (shape.equals("zigzag") && Math.abs(dx)<radius-1 && ((dx+dz)/4)%2!=0 && Math.abs(dz)>radius-4) continue;
            boolean stripe = (Math.abs(dx)%5==0 || Math.abs(dz)%5==0) && !edge;
            BlockState state = edge || stripe ? accent : floor;
            enqueue(center.offset(dx,0,dz), state);
            if (edge) for (int y=1; y<=3; y++) enqueue(center.offset(dx,y,dz), y==3 ? accent : Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        }
        int pillarHeight = hub ? 8 : (shape.equals("pillars") ? 9 : 4);
        for (int sx : new int[]{-radius+2, radius-2}) for (int sz : new int[]{-radius+2, radius-2}) {
            for (int y=1; y<=pillarHeight; y++) enqueue(center.offset(sx,y,sz), y==pillarHeight ? Blocks.SEA_LANTERN.defaultBlockState() : accent);
        }
        enqueue(center.offset(0,1,0), hub ? Blocks.GOLD_BLOCK.defaultBlockState() : accent);
        if (hub) {
            for (int dx=-5; dx<=5; dx++) for (int dz=-5; dz<=5; dz++)
                if (Math.abs(dx)==5 || Math.abs(dz)==5) enqueue(center.offset(dx,1,dz), Blocks.QUARTZ_BLOCK.defaultBlockState());
            for (int i=-12;i<=12;i++) {
                enqueue(center.offset(i,1,0), Blocks.GOLD_BLOCK.defaultBlockState());
                enqueue(center.offset(0,1,i), Blocks.GOLD_BLOCK.defaultBlockState());
            }
        } else if (shape.equals("bridge")) {
            for (int i=-radius-8;i<=radius+8;i++) for (int w=-2;w<=2;w++) {
                enqueue(center.offset(i,0,w), floor); enqueue(center.offset(w,0,i), floor);
            }
        } else if (shape.equals("parkour")) {
            for (int i=0;i<6;i++) enqueue(center.offset(-radius+3+i*4,1+i/2,-radius+3+i*3), accent);
        } else if (shape.equals("pillars")) {
            for (int sx=-1;sx<=1;sx++) for (int sz=-1;sz<=1;sz++) if (sx!=0 || sz!=0)
                for (int y=1;y<=5;y++) enqueue(center.offset(sx*5,y,sz*5), y==5 ? accent : floor);
        } else if (shape.equals("islands")) {
            for (int sx : new int[]{-7,7}) for (int sz : new int[]{-7,7})
                for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) enqueue(center.offset(sx+dx,0,sz+dz), accent);
        }
    }

    private static void enqueue(BlockPos pos, BlockState state) { QUEUE.addLast(new Placement(pos, state)); }

    public static void tick(MinecraftServer server) {
        if (!running || activeWorld == null || server != activeServer) return;
        int budget = 900;
        while (budget-- > 0 && !QUEUE.isEmpty()) {
            Placement p = QUEUE.removeFirst();
            activeWorld.setBlockAndUpdate(p.pos(), p.state());
        }
        if (QUEUE.isEmpty()) {
            running = false;
            activeWorld.setRespawnData(LevelData.RespawnData.of(activeWorld.dimension(), new BlockPos(0, FLOOR_Y + 1, 0), 0.0F, 0.0F));
            try {
                Files.createDirectories(marker.getParent());
                Files.writeString(marker, "PvP Practice AI generated; " + PracticeCatalog.platforms().size() + " platforms; Minecraft 1.21.11\n");
            } catch (Exception e) { PvPPracticeMod.LOGGER.error("Could not write PvP world marker", e); }
            for (ServerPlayer player : activeWorld.players()) player.teleportTo(0.5, FLOOR_Y + 1, 0.5);
            activeServer = null; activeWorld = null; marker = null;
            PvPPracticeMod.LOGGER.info("PvP Practice arena build completed.");
        }
    }
    private record Placement(BlockPos pos, BlockState state) {}
}
