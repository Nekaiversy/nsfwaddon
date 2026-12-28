package io.github.nekaiversy.nsfwaddon.gore;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.commands.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.io.IOException;
import java.util.WeakHashMap;
import java.util.Map;

public final class GoreRules {
    private static final Map<MinecraftServer,GoreLevel> WORLDS=new WeakHashMap<>();
    private static final java.util.function.Predicate<CommandSourceStack> OP=Commands.<CommandSourceStack>hasPermission(
            new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
    private GoreRules(){}
    private static Path path(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data/nsfwaddon/gore.txt");
    }
    private static GoreLevel load(MinecraftServer server) {
        try {
            var file=path(server);
            return Files.exists(file)?GoreLevel.parse(Files.readString(file).trim()):GoreLevel.MEDIUM;
        } catch(IOException e) {
            System.getLogger("nsfwaddon").log(System.Logger.Level.WARNING,"Cannot read Gore level",e);
            return GoreLevel.MEDIUM;
        }
    }
    public static GoreLevel level(MinecraftServer server) {return WORLDS.computeIfAbsent(server,GoreRules::load);}
    public static GoreLevel level(ServerPlayer p) {return level(p.level().getServer());}
    private static boolean admin(CommandSourceStack source) {
        return OP.test(source) || (source.getEntity() instanceof ServerPlayer p &&
                source.getServer().isSingleplayerOwner(p.nameAndId()));
    }
    private static void sync(ServerPlayer p,boolean open) {
        new GoreEvent(open?GoreEvent.OPEN:GoreEvent.SYNC,p.getId(),level(p).ordinal(),
                admin(p.createCommandSourceStack())?1:0,0,0,0).send(p);
    }
    private static int set(CommandSourceStack source,GoreLevel value) {
        if(!admin(source)) {source.sendFailure(Component.translatable("commands.generic.permission"));return 0;}
        var server=source.getServer();
        Path file=path(server), temp=file.resolveSibling("gore.tmp");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(temp,value.id()+"\n");
            try { Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch(AtomicMoveNotSupportedException e){ Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING); }
        } catch(IOException e) {
            source.sendFailure(Component.translatable("nsfwaddon.gore.io"));return 0;
        }
        WORLDS.put(server,value);
        for(var p:server.getPlayerList().getPlayers()) sync(p,false);
        source.sendSuccess(()->Component.translatable("nsfwaddon.gore.set",label(value)),true);
        return 1;
    }
    public static Component label(GoreLevel level) {return Component.translatable("nsfwaddon.gore."+level.id());}
    public static void register(){
        Falls.register();
        Tissues.register();
        PayloadTypeRegistry.clientboundPlay().register(GoreEvent.TYPE,GoreEvent.CODEC);
        ServerPlayConnectionEvents.JOIN.register((h,sender,server)->sync(h.player,false));
        ServerLifecycleEvents.SERVER_STOPPED.register(WORLDS::remove);
        CommandRegistrationCallback.EVENT.register((dispatcher,registry,env)->{
            var set=Commands.literal("setGoreLvL");
            for(var choice:GoreLevel.values())
                set.then(Commands.literal(choice.id()).executes(ctx->set(ctx.getSource(),choice)));
            dispatcher.register(Commands.literal("nsfw").then(Commands.literal("gui").executes(ctx->{
                sync(ctx.getSource().getPlayerOrException(),true);return 1;
            })).then(set));
        });
    }
}
