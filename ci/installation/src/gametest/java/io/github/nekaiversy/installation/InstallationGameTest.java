package io.github.nekaiversy.installation;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.safedecimal.decayingaftermath.client.ClientMedicalState;
import io.github.safedecimal.decayingaftermath.client.MedicalClient;
import io.github.safedecimal.decayingaftermath.medical.BodyPart;
import io.github.safedecimal.decayingaftermath.medical.BodySnapshot;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Run against the actual installed files. No addon class may be linked by this test. */
public final class InstallationGameTest implements FabricClientGameTest {
    private static void check(boolean condition, String explanation) {
        if (!condition) throw new AssertionError(explanation);
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static boolean available(MinecraftServer server, String command, boolean admin) {
        var source = player(server).createCommandSourceStack().withPermission(
                admin ? LevelBasedPermissionSet.GAMEMASTER : PermissionSet.NO_PERMISSIONS);
        var parsed = server.getCommands().parseBox().parse(command, ParseContext.of(source));
        try {
            parsed.unpack();
            return true;
        } catch (CommandSyntaxException expected) {
            return false;
        }
    }

    private static void execute(MinecraftServer server, String command, boolean admin) {
        var result = new AtomicInteger();
        var source = player(server).createCommandSourceStack()
                .withPermission(admin ? LevelBasedPermissionSet.GAMEMASTER : PermissionSet.NO_PERMISSIONS)
                .withCallback((ok, value) -> result.set(ok ? value : 0));
        server.getCommands().performPrefixedCommand(source, command);
        check(result.get() == 1, "Command failed: " + command);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        String profile = System.getProperty("installation.profile");
        boolean both = "both".equals(profile);
        check(both || "base".equals(profile), "Missing installation profile");
        var loader = FabricLoader.getInstance();
        check(loader.isModLoaded("abjection"), "Base mod missing");
        check(loader.isModLoaded("nsfwaddon") == both, "Unexpected addon installation");
        var properties = new Properties();
        properties.setProperty("level-name", "installation-" + profile);
        properties.setProperty("view-distance", "3");
        properties.setProperty("simulation-distance", "4");
        properties.setProperty("server-ip", "127.0.0.1");
        try (var server = context.worldBuilder().createServer(properties);
             var connection = server.connect()) {
            context.waitFor(c -> c.player != null && c.gui.screen() == null && ClientMedicalState.received());
            server.waitFor(s -> player(s).connection.hasClientLoaded());
            server.runOnServer(s -> {
                var p = player(s);
                p.setGameMode(GameType.SURVIVAL);
                check(available(s, "suicide", false) == both, "Unexpected public command");
                for (String root : new String[]{"abjection", "aftermath"}) {
                    check(available(s, root + " status", false), "Missing base command " + root);
                    check(!available(s, root + " self_harm", false), "Permission check failed");
                    check(available(s, root + " self_harm", true) == both, "Unexpected admin command " + root);
                }
                var body = ServerMedicalSystem.get(p);
                body.adminSetMode(BodySnapshot.Mode.DYING);
                body.adminSetPart(BodyPart.TORSO, "integrity", .05f);
                ServerMedicalSystem.syncNow(p);
            });
            context.waitFor(c -> ClientMedicalState.snapshot().mode() == BodySnapshot.Mode.DYING);
            context.waitTicks(8);
            context.runOnClient(c -> {
                var screen = c.gui.screen();
                if (both) check(screen != null && screen.getClass().getSimpleName().equals("CrisisScreen"),
                        "Expected optional crisis UI, found " + screen);
                else check(screen == null, "Base mod showed an optional prompt: " + screen);
            });
            server.runOnServer(s -> ServerMedicalSystem.healFully(player(s)));
            context.waitFor(c -> ClientMedicalState.snapshot().mode() == BodySnapshot.Mode.CONSCIOUS
                    && c.gui.screen() == null);
            if (both) {
                server.runOnServer(s -> {
                    player(s).getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
                    execute(s, "abjection self_harm", true);
                    check(!ServerMedicalSystem.startSleep(player(s)), "Conflicting sleep action");
                });
                context.waitFor(c -> c.gui.screen() != null
                        && c.gui.screen().getClass().getSimpleName().equals("SelfHarmScreen"), 120);
                context.waitTicks(4);
                context.runOnClient(c -> check(MedicalClient.blocksInventory(c), "Inventory lock missing"));
                server.runOnServer(s -> ServerMedicalSystem.healFully(player(s)));
                context.waitFor(c -> c.gui.screen() == null && !MedicalClient.blocksInventory(c));
                server.runOnServer(s -> execute(s, "suicide", false));
                context.waitFor(MedicalClient::blocksPause, 60);
                server.runOnServer(s -> ServerMedicalSystem.reviveNow(player(s)));
                context.waitFor(c -> !MedicalClient.blocksPause(c), 60);
                context.waitTicks(90);
                server.runOnServer(s -> check(player(s).isAlive()
                        && ServerMedicalSystem.get(player(s)).mode() == BodySnapshot.Mode.CONSCIOUS,
                        "Cancelled action survived a full recovery"));
            }
            if (both) {
                server.runOnServer(s -> execute(s,"nsfw gui",true));
                context.waitFor(c -> c.gui.screen()!=null && c.gui.screen().getClass().getSimpleName().equals("GoreScreen"),120);
                context.waitTicks(4);
                context.runOnClient(c->c.gui.toastManager().clear());
                context.waitTicks(2);
                context.takeScreenshot("gameplay");
                context.runOnClient(c -> c.gui.screen().onClose());
                for (String level : new String[]{"low","medium","hard","realistic"}) {
                    server.runOnServer(s -> execute(s,"nsfw setGoreLvL "+level,true));
                    context.waitTicks(3);
                }
                server.runOnServer(s -> {
                    execute(s,"nsfw setGoreLvL realistic",true);
                });
                for(float phase:new float[]{-1,-2,.2f,.46f,.5f,.67f,.82f}){
                    context.runOnClient(c->c.gui.setScreen(new Scene(phase)));
                    context.waitTicks(3);
                    context.takeScreenshot("scene"+Math.round(phase*100));
                }
                context.runOnClient(c->c.gui.setScreen(null));
                server.runOnServer(s -> {
                    execute(s,"nsfw setGoreLvL hard",true);
                    var p=player(s);
                    var model=ServerMedicalSystem.get(p);
                    model.adminSetPart(BodyPart.RIGHT_ARM,"infection",.35f);
                    model.adminSetFracture(BodyPart.RIGHT_ARM,true);
                    p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
                    model.kill();
                });
                context.waitTicks(2);
                server.runOnServer(s -> {
                    var p=player(s);
                    var body=ServerMedicalSystem.get(p).snapshot();
                    check(p.getOffhandItem().isEmpty(),"Totem was not consumed");
                    check(body.mode()==BodySnapshot.Mode.UNCONSCIOUS,"Hard rescue failed "+body.mode());
                    check(body.part(BodyPart.RIGHT_ARM).fractured() && body.part(BodyPart.RIGHT_ARM).infection()>.3f,"Wounds were healed");
                    check(!p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"Full regeneration was applied");
                    ServerMedicalSystem.healFully(p);
                    execute(s,"nsfw setGoreLvL medium",true);
                });
                context.waitTicks(55);
            }
            System.out.println("INSTALLATION_PASS profile=" + profile + " commands, permissions, HUD and recovery");
        }
    }
}
