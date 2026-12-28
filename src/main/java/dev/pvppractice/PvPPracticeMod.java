package dev.pvppractice;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public final class PvPPracticeMod implements ModInitializer {
    public static final String MOD_ID = "pvppractice";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override public void onInitialize() {
        BotFeatureCatalog.load(); KitCatalog.load(); PracticeCatalog.load();
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.dimension() != Level.OVERWORLD) return;
            Path root = server.getWorldPath(LevelResource.ROOT);
            BotSettings.configureWorld(root);
            BotFeatureCatalog.configureWorld(root);
            String folder = root.getFileName() == null ? "" : root.getFileName().toString();
            if (!folder.equalsIgnoreCase("PvP Practice")) return;
            Path marker = root.resolve("pvppractice.generated");
            if (Files.exists(marker)) {
                world.setRespawnData(LevelData.RespawnData.of(world.dimension(), new BlockPos(0, PracticeArenaBuilder.FLOOR_Y + 1, 0), 0.0F, 0.0F));
                LOGGER.info("PvP Practice world already generated.");
                return;
            }
            PracticeArenaBuilder.begin(server, world, marker);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> { PracticeArenaBuilder.tick(server); BotManager.tick(server); });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(Commands.literal("pvp")
            .then(Commands.literal("menu").executes(ctx -> {
                ctx.getSource().sendSuccess(() -> Component.literal(
                    "§6§lPvP PRACTICE AI\n"+
                    "§e/pvp arena list [page] §7- browse 128 platforms\n"+
                    "§e/pvp arena <id> §7- teleport to a platform\n"+
                    "§e/pvp bot spawn <easy|human|hard> [kit] §7- spawn an imperfect sparring bot\n"+
                    "§e/pvp bot limit <unlimited|number> §7- configure your bot cap\n"+
                    "§e/pvp bot stop §7- remove your bots\n"+
                    "§e/pvp bot features [page] §7- browse 1,024 behaviour modifiers\n"+
                    "§e/pvp kit list [page] §7- browse 416 loadouts; save custom kits too\n"+
                    "§e/pvp drill list [page] §7- browse 128 drills\n"+
                    "§e/pvp mode list [page] §7- browse 64 session presets\n"+
                    "§e/pvp mutator list [page] §7- browse 64 rule presets\n"+
                    "§e/pvp stats §7- catalog and bot counts"), false); return 1;
            }))
            .then(Commands.literal("arena")
                .then(Commands.literal("list").executes(ctx -> showPlatformPage(ctx.getSource(),1))
                    .then(Commands.argument("page",IntegerArgumentType.integer(1)).executes(ctx -> showPlatformPage(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"page")))))
                .then(Commands.argument("name",StringArgumentType.word()).executes(ctx -> {
                    ServerPlayer player=ctx.getSource().getPlayerOrException(); String name=StringArgumentType.getString(ctx,"name").toLowerCase(Locale.ROOT);
                    BlockPos pos=PracticeArenaBuilder.destination(name);
                    if(pos==null){ctx.getSource().sendFailure(Component.literal("Unknown platform. Use /pvp arena list."));return 0;}
                    player.teleportTo(pos.getX()+0.5,pos.getY()+1,pos.getZ()+0.5);
                    ctx.getSource().sendSuccess(()->Component.literal("Teleported to platform: "+name),false);return 1;
                })))
            .then(Commands.literal("bot")
                .then(Commands.literal("spawn").then(Commands.argument("difficulty",StringArgumentType.word())
                    .executes(ctx -> spawnBot(ctx.getSource(),StringArgumentType.getString(ctx,"difficulty"),"sword_classic"))
                    .then(Commands.argument("kit",StringArgumentType.greedyString()).executes(ctx -> spawnBot(ctx.getSource(),StringArgumentType.getString(ctx,"difficulty"),StringArgumentType.getString(ctx,"kit"))))))
                .then(Commands.literal("limit").executes(ctx -> {
                    int cap=BotSettings.maxBotsPerPlayer();
                    ctx.getSource().sendSuccess(()->Component.literal(cap==0?"Bot limit: UNLIMITED. Configure with /pvp bot limit <number>.":"Bot limit: "+cap+" bots per player."),false);return 1;
                }).then(Commands.argument("value",StringArgumentType.word()).executes(ctx -> {
                    String value=StringArgumentType.getString(ctx,"value"); int cap;
                    if(value.equalsIgnoreCase("unlimited")||value.equalsIgnoreCase("off")) cap=0;
                    else {try{cap=Integer.parseInt(value);if(cap<1||cap>1000000)throw new NumberFormatException();}
                        catch(NumberFormatException e){ctx.getSource().sendFailure(Component.literal("Use unlimited or a whole number from 1 to 1000000."));return 0;}}
                    BotSettings.setMaxBotsPerPlayer(cap);
                    ctx.getSource().sendSuccess(()->Component.literal(cap==0?"Bot cap removed. Spawning is unlimited (performance depends on your device/server).":"Bot cap set to "+cap+" bots per player."),false);return 1;
                })))
                .then(Commands.literal("count").executes(ctx -> {
                    ServerPlayer p=ctx.getSource().getPlayerOrException();
                    ctx.getSource().sendSuccess(()->Component.literal("Your active bots: "+BotManager.countOwned(p.getUUID())),false);return 1;
                }))
                .then(Commands.literal("stop").executes(ctx -> {
                    ServerPlayer p=ctx.getSource().getPlayerOrException(); int removed=BotManager.removeOwned(p.getUUID());
                    ctx.getSource().sendSuccess(()->Component.literal("Removed "+removed+" practice bot(s)."),false);return 1;
                }))
                .then(Commands.literal("features").executes(ctx -> showFeaturePage(ctx.getSource(),1))
                    .then(Commands.argument("page",IntegerArgumentType.integer(1)).executes(ctx -> showFeaturePage(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"page")))))
                .then(Commands.literal("feature").then(Commands.argument("id",StringArgumentType.word()).then(Commands.argument("state",StringArgumentType.word()).executes(ctx -> {
                    String id=StringArgumentType.getString(ctx,"id"),state=StringArgumentType.getString(ctx,"state");
                    if(!BotFeatureCatalog.exists(id)){ctx.getSource().sendFailure(Component.literal("Unknown modifier. Use /pvp bot features."));return 0;}
                    boolean enabled=state.equalsIgnoreCase("on")||state.equalsIgnoreCase("true");
                    if(!enabled&&!state.equalsIgnoreCase("off")&&!state.equalsIgnoreCase("false")){ctx.getSource().sendFailure(Component.literal("State must be on or off."));return 0;}
                    BotFeatureCatalog.setEnabled(id,enabled);ctx.getSource().sendSuccess(()->Component.literal(id+" is "+(enabled?"ON":"OFF")),false);return 1;
                })))))
            .then(Commands.literal("kit")
                .then(Commands.literal("list").executes(ctx -> showKitPage(ctx.getSource(),1)).then(Commands.argument("page",IntegerArgumentType.integer(1)).executes(ctx -> showKitPage(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"page")))))
                .then(Commands.literal("apply").then(Commands.argument("name",StringArgumentType.greedyString()).executes(ctx -> {
                    ServerPlayer p=ctx.getSource().getPlayerOrException();String name=StringArgumentType.getString(ctx,"name");boolean ok=KitManager.apply(ctx.getSource().getServer(),p,name);
                    if(ok)ctx.getSource().sendSuccess(()->Component.literal("Equipped kit: "+name),false);else ctx.getSource().sendFailure(Component.literal("Kit not found. Use /pvp kit list or /pvp kit save <name>."));return ok?1:0;
                })))
                .then(Commands.literal("save").then(Commands.argument("name",StringArgumentType.greedyString()).executes(ctx -> {
                    ServerPlayer p=ctx.getSource().getPlayerOrException();String name=StringArgumentType.getString(ctx,"name");boolean ok=KitManager.save(ctx.getSource().getServer(),p,name);
                    ctx.getSource().sendSuccess(()->Component.literal(ok?"Saved custom kit: "+name:"Could not save kit name."),false);return ok?1:0;
                }))))
            .then(Commands.literal("drill")
                .then(Commands.literal("list").executes(ctx -> showDrillPage(ctx.getSource(),1))
                    .then(Commands.argument("page",IntegerArgumentType.integer(1)).executes(ctx -> showDrillPage(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"page")))))
                .then(Commands.argument("id",StringArgumentType.word()).executes(ctx -> {
                    var drill=PracticeCatalog.drill(StringArgumentType.getString(ctx,"id"));
                    if(drill==null){ctx.getSource().sendFailure(Component.literal("Unknown drill. Use /pvp drill list."));return 0;}
                    ctx.getSource().sendSuccess(()->Component.literal("§6"+drill.name()+" §7("+drill.durationSeconds()+"s)\n§eObjective: §f"+drill.objective()+"\n§7"+drill.description()),false);return 1;
                })))
            .then(Commands.literal("mode")
                .then(Commands.literal("list").executes(ctx -> showModePage(ctx.getSource(),1))
                    .then(Commands.argument("page",IntegerArgumentType.integer(1)).executes(ctx -> showModePage(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"page")))))
                .then(Commands.argument("id",StringArgumentType.word()).executes(ctx -> {
                    var mode=PracticeCatalog.mode(StringArgumentType.getString(ctx,"id"));
                    if(mode==null){ctx.getSource().sendFailure(Component.literal("Unknown mode. Use /pvp mode list."));return 0;}
                    ctx.getSource().sendSuccess(()->Component.literal("§6"+mode.name()+"\n§7"+mode.description()+"\n§8Preset description only; mode-specific match rules are not yet automated."),false);return 1;
                })))
            .then(Commands.literal("mutator")
                .then(Commands.literal("list").executes(ctx -> showMutatorPage(ctx.getSource(),1))
                    .then(Commands.argument("page",IntegerArgumentType.integer(1)).executes(ctx -> showMutatorPage(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"page")))))
                .then(Commands.argument("id",StringArgumentType.word()).executes(ctx -> {
                    var mutator=PracticeCatalog.mutator(StringArgumentType.getString(ctx,"id"));
                    if(mutator==null){ctx.getSource().sendFailure(Component.literal("Unknown mutator. Use /pvp mutator list."));return 0;}
                    ctx.getSource().sendSuccess(()->Component.literal("§6"+mutator.name()+"\n§7"+mutator.description()+"\n§8Preset description only; this mutator is not yet applied to world physics."),false);return 1;
                })))
            .then(Commands.literal("stats").executes(ctx -> {
                ServerPlayer p=ctx.getSource().getPlayerOrException();int limit=BotSettings.maxBotsPerPlayer();
                ctx.getSource().sendSuccess(()->Component.literal("Bots: "+BotManager.countOwned(p.getUUID())+" / "+(limit==0?"unlimited":limit)+" | Kits: "+KitCatalog.all().size()+" | Bot modifiers: "+BotFeatureCatalog.all().size()+" | Platforms: "+PracticeCatalog.platforms().size()+" | Drills: "+PracticeCatalog.drills().size()+" | Modes: "+PracticeCatalog.modes().size()+" | Mutators: "+PracticeCatalog.mutators().size()),false);return 1;
            }))
        ));
        LOGGER.info("PvP Practice AI loaded: {} kits, {} bot modifiers, {} platforms, {} drills, {} modes, {} mutators.",KitCatalog.all().size(),BotFeatureCatalog.all().size(),PracticeCatalog.platforms().size(),PracticeCatalog.drills().size(),PracticeCatalog.modes().size(),PracticeCatalog.mutators().size());
    }

    private static int spawnBot(CommandSourceStack source,String difficulty,String kit) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("This command can only be used by a player."));
            return 0;
        }
        boolean spawned=BotManager.spawn(source.getLevel(),player,difficulty,kit);
        if(spawned){
            int count=BotManager.countOwned(player.getUUID());
            source.sendSuccess(()->Component.literal("Spawned "+difficulty+" bot with "+kit+". You now have "+count+" active bots."),false);
            if(count==32||count==64||count==128) source.sendSuccess(()->Component.literal("Performance notice: "+count+" bots are active. Lower simulation detail or set /pvp bot limit if needed."),false);
            return 1;
        }
        source.sendFailure(Component.literal("Your configured bot limit has been reached. Use /pvp bot limit unlimited or /pvp bot stop."));return 0;
    }

    private static <T> int showPage(CommandSourceStack source,List<T> entries,int page,int pageSize,String title,java.util.function.Function<T,String> line) {
        int pages=Math.max(1,(entries.size()+pageSize-1)/pageSize);
        if(page>pages){source.sendFailure(Component.literal("Page must be between 1 and "+pages+"."));return 0;}
        source.sendSuccess(()->Component.literal("§6"+title+" — page "+page+"/"+pages+" | "+entries.size()+" entries"),false);
        int start=(page-1)*pageSize;
        for(T entry:entries.subList(start,Math.min(start+pageSize,entries.size()))) source.sendSuccess(()->Component.literal("§e"+line.apply(entry)),false);
        return 1;
    }
    private static int showKitPage(CommandSourceStack s,int p){
        int result=showPage(s,KitCatalog.all(),p,16,"PvP kits",k->k.id()+" — "+k.name());
        if(result>0 && p==1){
            for(String name:KitManager.customNames(s.getServer()))
                s.sendSuccess(()->Component.literal("§bcustom:"+name),false);
        }
        return result;
    }
    private static int showFeaturePage(CommandSourceStack s,int p){return showPage(s,BotFeatureCatalog.all(),p,24,"Bot behaviour modifiers",f->f.id()+" ["+f.group()+"] "+(BotFeatureCatalog.enabled(f.id())?"ON":"OFF"));}
    private static int showPlatformPage(CommandSourceStack s,int p){return showPage(s,PracticeCatalog.platforms(),p,16,"Training platforms (teleport with /pvp arena <id>)",a->a.id()+" — "+a.name()+" ["+a.layout()+"]");}
    private static int showDrillPage(CommandSourceStack s,int p){return showPage(s,PracticeCatalog.drills(),p,16,"Training drills (view one with /pvp drill <id>)",d->d.id()+" — "+d.name());}
    private static int showModePage(CommandSourceStack s,int p){return showPage(s,PracticeCatalog.modes(),p,16,"Session mode presets",m->m.id()+" — "+m.name());}
    private static int showMutatorPage(CommandSourceStack s,int p){return showPage(s,PracticeCatalog.mutators(),p,16,"Rule mutator presets",m->m.id()+" — "+m.name());}
}
