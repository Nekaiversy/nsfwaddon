package io.github.nekaiversy.installation;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.safedecimal.decayingaftermath.client.ClientMedicalState;
import io.github.safedecimal.decayingaftermath.client.MedicalClient;
import io.github.safedecimal.decayingaftermath.medical.BodyPart;
import io.github.safedecimal.decayingaftermath.medical.BodySnapshot;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import java.util.Properties;
import io.github.safedecimal.decayingaftermath.ragdola.RagWorld;
import net.minecraft.client.CameraType;
import net.minecraft.world.InteractionHand;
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
        try (var server = context.worldBuilder().createServer(properties)) {
            if(both){
                try(var connection=server.connect()){
                    context.waitFor(c->c.player!=null&&c.gui.screen()==null&&ClientMedicalState.received());
                    server.runOnServer(s->{
                        var result=new AtomicInteger();
                        var source=player(s).createCommandSourceStack().withPermission(PermissionSet.NO_PERMISSIONS)
                                .withCallback((ok,value)->result.set(ok?value:0));
                        s.getCommands().performPrefixedCommand(source,"nsfw setGoreLvL realistic");
                        check(result.get()==0,"Non-operator changed level");
                        execute(s,"nsfw setGoreLvL low",true);
                    });
                    context.waitFor(c->setting().equals("LOW"));
                }
                server.waitFor(s->s.getPlayerList().getPlayers().isEmpty());
            }
            try(var connection=server.connect()){
            context.waitFor(c -> c.player != null && c.gui.screen() == null && ClientMedicalState.received());
            server.waitFor(s -> player(s).connection.hasClientLoaded());
            if(both){
                context.waitFor(c->setting().equals("LOW"));
                server.runOnServer(s->execute(s,"nsfw setGoreLvL medium",true));
                context.waitFor(c->setting().equals("MEDIUM"));
            }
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
                context.waitFor(c->setting().equals("REALISTIC"));
                context.runOnClient(c->{
                    var screen=new io.github.safedecimal.decayingaftermath.client.MedicalInventoryScreen(c.player);
                    c.gui.setScreen(screen);
                    try{
                        var part=screen.getClass().getDeclaredField("selected");
                        part.setAccessible(true);
                        part.set(screen,BodyPart.TORSO);
                    }catch(ReflectiveOperationException e){throw new AssertionError(e);}
                });
                context.waitTicks(4);
                context.takeScreenshot("inventory");
                context.runOnClient(c->c.gui.screen().onClose());
                for(float phase:new float[]{-1,-2,-3,-4,-5,.2f,.46f,.5f,.67f,.82f}){
                    context.runOnClient(c->{
                        LandingProbe.phase=phase==-3?.82:phase<=-4?.32:-1;
                        c.gui.setScreen(new Scene(phase));
                    });
                    context.waitTicks(3);
                    context.takeScreenshot("scene"+Math.round(phase*100));
                }
                context.runOnClient(c->c.gui.setScreen(null));
                for(String standard:new String[]{"low","medium"}){
                    server.runOnServer(s->{
                        execute(s,"nsfw setGoreLvL "+standard,true);
                        var p=player(s);
                        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
                        ServerMedicalSystem.get(p).kill();
                    });
                    context.waitTicks(3);
                    server.runOnServer(s->{
                        var p=player(s);
                        check(p.getOffhandItem().isEmpty()&&ServerMedicalSystem.get(p).mode()!=BodySnapshot.Mode.DEAD,
                                "Normal totem failed: "+standard);
                        check(p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"Missing normal regeneration");
                        ServerMedicalSystem.healFully(p);
                    });
                }
                server.runOnServer(s -> {
                    execute(s,"nsfw setGoreLvL hard",true);
                    var p=player(s);
                    var model=ServerMedicalSystem.get(p);
                    model.adminSetPart(BodyPart.RIGHT_ARM,"infection",.35f);
                    model.adminSetFracture(BodyPart.RIGHT_ARM,true);
                    p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
                    model.kill();
                    model.adminSetVitals(.05f,.08f,.01f,.2f);
                    model.adminSetPart(BodyPart.TORSO,"integrity",.02f);
                });
                context.waitTicks(2);
                server.runOnServer(s -> {
                    var p=player(s);
                    var body=ServerMedicalSystem.get(p).snapshot();
                    check(p.getOffhandItem().isEmpty(),"Totem was not consumed");
                    check(body.mode()==BodySnapshot.Mode.UNCONSCIOUS,"Hard rescue failed "+body.mode());
                    check(body.part(BodyPart.RIGHT_ARM).fractured() && body.part(BodyPart.RIGHT_ARM).infection()>.3f,"Wounds were healed");
                    check(body.blood()>.24f&&body.oxygen()>.28f&&body.energy()>.18f&&body.bpm()>0
                            &&body.part(BodyPart.TORSO).integrity()>=.149f,"Rescue reserve missing");
                    check(!p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)
                            &&!p.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION)
                            &&!p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE),"Full buff was applied");
                    ServerMedicalSystem.healFully(p);
                    execute(s,"nsfw setGoreLvL medium",true);
                });
                context.waitTicks(55);
                context.runOnClient(c->c.gui.toastManager().clear());
            }
            if(both){
                server.runOnServer(s->{
                    execute(s,"nsfw setGoreLvL realistic",true);
                    var p=player(s);
                    p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
                    p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.TOTEM_OF_UNDYING));
                    var m=ServerMedicalSystem.get(p);
                    ServerMedicalSystem.applyDamage(p,p.damageSources().fall(),2000);
                    check(m.mode()==BodySnapshot.Mode.DEAD,"False totem cancelled death");
                    check(p.getMainHandItem().isEmpty()&&p.getOffhandItem().is(Items.TOTEM_OF_UNDYING),"Wrong totem count");
                    check(!p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"False buff");
                });
                context.waitTicks(10);
                context.runOnClient(c -> {
                    try {
                        var type=Class.forName("io.github.nekaiversy.nsfwaddon.client.TotemBreak");
                        check((boolean)type.getMethod("active").invoke(null),"Realistic totem animation did not start");
                    } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
                });
                context.takeScreenshot("death-totem");
                context.waitTicks(14);
                context.takeScreenshot("death-break");
            }
            }
            System.out.println("INSTALLATION_PASS profile=" + profile + " commands, permissions, HUD and recovery");
        }

        if(both)singleplayer(context);
    }

    private static String setting(){
        try {
            return Class.forName("io.github.nekaiversy.nsfwaddon.client.GoreClient").getField("level").get(null).toString();
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }

    // Seed elapsed time rather than waiting three minutes, then use real treatment and disk persistence.
    private static int[] tissue(MinecraftServer server,int[] elapsed){
        try{
            var type=Class.forName("io.github.nekaiversy.nsfwaddon.gore.Tissues");
            var body=ServerMedicalSystem.get(player(server));
            var state=type.getMethod("of",body.getClass()).invoke(null,body);
            if(elapsed!=null)type.getMethod("load",int[].class).invoke(state,(Object)elapsed);
            return (int[])type.getMethod("save").invoke(state);
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }

    private static void singleplayer(ClientGameTestContext context){
        net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave saved;
        try(var world=context.worldBuilder().create()){
            saved=world.getWorldSave();
            var server=world.getServer();
            context.waitFor(c->c.player!=null&&c.gui.screen()==null&&ClientMedicalState.received());
            check(setting().equals("MEDIUM"),"World setting leaked");
            server.runOnServer(s->execute(s,"nsfw setGoreLvL hard",false));
            context.waitFor(c->setting().equals("HARD"));
            server.runCommand("fill -8 115 -8 8 115 8 minecraft:stone");
            server.runCommand("tp @a 0.5 116 0.5 0 26");
            server.runCommand("gamemode survival @a");
            context.waitFor(c->c.player.onGround()&&Math.abs(c.player.getY()-116)<.2);
            context.runOnClient(c->{c.gui.toastManager().clear();c.options.setCameraType(CameraType.THIRD_PERSON_BACK);});
            server.runCommand("tp @a 0.5 179 0.5 0 22");
            context.waitFor(c->c.player.getY()>120&&c.player.fallDistance>=14);
            context.takeScreenshot("hard-fall");
            context.waitTicks(6);
            context.takeScreenshot("hard-turn");
            server.runOnServer(s->{
                var p=player(s);
                check(RagWorld.live(p)==null,"Hard took full control");
                p.teleportTo(.5,116,.5);
                ServerMedicalSystem.healFully(p);
                execute(s,"nsfw setGoreLvL realistic",false);
            });
            context.waitTicks(12);
            // Isolate motor recovery from incapacitating injuries without using creative flight.
            server.runOnServer(s->player(s).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE).setBaseValue(128));
            server.runCommand("tp @a 0.5 205 0.5 0 12");
            context.waitFor(c->RagWorld.live(c.player)!=null,100);
            context.takeScreenshot("real-fall");
            context.waitTicks(6);
            context.takeScreenshot("real-turn");
            context.runOnClient(c->c.options.setCameraType(CameraType.FIRST_PERSON));
            context.waitTicks(3);
            context.takeScreenshot("real-head");
            context.runOnClient(c->{
                var camera=c.gameRenderer.mainCamera();
                var up=new org.joml.Vector3f(0,1,0).rotate(camera.rotation());
                var forward=new org.joml.Vector3f(0,0,-1).rotate(camera.rotation());
                check(up.dot(camera.upVector())>.999f && forward.dot(camera.forwardVector())>.999f,
                        "Camera axes disagree with the rendered head");
                System.out.println("CAMERA_PASS up="+up+" forward="+forward);
            });
            server.runOnServer(s->{
                var p=player(s);
                check(!ServerMedicalSystem.canAct(p),"Realistic actions not locked");
                check(!p.tryToStartFallFlying(),"Gliding allowed during uncontrolled rotation");
            });
            context.runOnClient(c->c.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitTicks(12);
            context.takeScreenshot("real-tumble");
            context.waitFor(c->c.player.getY()<118,160);
            context.takeScreenshot("real-landing");
            context.waitTicks(30);
            server.runOnServer(s->{
                var p=player(s);
                var rag=RagWorld.live(p);
                System.out.println("LANDING y="+p.getY()+" mode="+ServerMedicalSystem.get(p).mode()
                        +" rag="+(rag!=null)+" canAct="+ServerMedicalSystem.canAct(p));
                check(rag==null&&ServerMedicalSystem.canAct(p),"Healthy player unable to stand after landing");
                p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE).setBaseValue(3);
                execute(s,"nsfw setGoreLvL hard",false);
                LandingProbe.calls.set(0);
            });
            context.takeScreenshot("recovered");
            server.runCommand("tp @a 0.5 125 0.5 0 12");
            context.waitFor(c->c.player.getY()>120);
            context.waitFor(c->c.player.onGround()&&c.player.getY()<117);
            context.waitTicks(6);
            server.runOnServer(s->{
                var p=player(s);
                check(LandingProbe.calls.get()==1,"Expected one medical impact, got "+LandingProbe.calls.get());
                System.out.println("IMPACT_PASS medicalHits="+LandingProbe.calls.get());
                execute(s,"nsfw setGoreLvL realistic",false);
                ServerMedicalSystem.healFully(p);
                p.setGameMode(GameType.CREATIVE);
            });
            context.waitTicks(8);
            server.runOnServer(s->{
                var p=player(s);
                p.setGameMode(GameType.SURVIVAL);
                ServerMedicalSystem.healFully(p);
                io.github.safedecimal.decayingaftermath.blooda.Blooda.hurt(p,p.damageSources().explosion(null,null),18);
                var rag=RagWorld.live(p);
                check(rag!=null&&rag.segments().stream().filter(seg->seg.parent()<0).count()==2,"Spine did not separate");
            });
            context.runOnClient(c->c.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitFor(c -> {
                var rag=RagWorld.live(c.player);
                return rag!=null && rag.segments().stream().filter(part->part.parent()<0).count()==2;
            },80);
            context.waitTicks(18);
            context.runOnClient(c->{
                var pose=RagWorld.live(c.player).segments();
                double distance=pose.get(0).center().distanceTo(pose.get(1).center());
                check(distance>.45,"Client still drawing a joined torso");
                System.out.println("SPLIT_PASS clientRoots=2 distance="+distance);
            });
            context.runOnClient(c->{c.player.setYRot(90);c.player.setXRot(27);});
            context.waitTicks(3);
            context.takeScreenshot("segments");
            server.runOnServer(s->{
                var p=player(s);
                check(RagWorld.live(p)!=null&&!ServerMedicalSystem.canAct(p),"Separation lost after tick");
                ServerMedicalSystem.healFully(p);
            });
            context.runOnClient(c->c.options.setCameraType(CameraType.FIRST_PERSON));
            context.waitFor(c->RagWorld.live(c.player)==null,60);
            server.runOnServer(s->check(ServerMedicalSystem.canAct(player(s)),"Treatment did not restore control"));
            server.runCommand("tp @a 0.5 116 -6.5 0 -44");
            context.waitTicks(8);
            var herd=new java.util.ArrayList<net.minecraft.world.entity.Mob>();
            server.runOnServer(s->{
                var level=player(s).level();
                LandingProbe.measure=true;
                for(int i=0;i<12;i++){
                    var cow=net.minecraft.world.entity.EntityTypes.COW.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
                    cow.setPos((i%4)*2.5-3.5,145,(i/4)*2.5+1);
                    cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE).setBaseValue(100);
                    check(level.addFreshEntity(cow),"Could not add herd");
                    herd.add(cow);
                }
            });
            context.waitTicks(21);
            server.runOnServer(s->{
                var cow=herd.getFirst();
                System.out.println("HERD y="+cow.getY()+" drop="+cow.fallDistance+" navigation="+cow.getNavigation().getClass().getName()
                        +" packets="+LandingProbe.packets+" draws="+LandingProbe.draws);
            });
            context.takeScreenshot("mob-fall");
            context.waitTicks(6);
            context.takeScreenshot("mob-turn");
            context.waitTicks(32);
            server.runOnServer(s->{
                LandingProbe.measure=false;
                check(herd.stream().allMatch(m->m.isAlive()&&m.onGround()),"Herd did not land");
                herd.forEach(net.minecraft.world.entity.Mob::discard);
                var body=ServerMedicalSystem.get(player(s));
                int[] state=tissue(s,null);
                state[BodyPart.LEFT_ARM.ordinal()]=30;
                state[BodyPart.RIGHT_ARM.ordinal()]=180;
                tissue(s,state);
                for(var arm:new BodyPart[]{BodyPart.LEFT_ARM,BodyPart.RIGHT_ARM})
                    body.treat(arm,io.github.safedecimal.decayingaftermath.medical.TreatmentKind.ANTISEPTIC,1);
                body.damage(BodyPart.TORSO,5f,io.github.safedecimal.decayingaftermath.medical.DamageKind.PUNCTURE,
                        io.github.safedecimal.decayingaftermath.medical.TorsoRegion.LEFT_ABDOMEN);
                ServerMedicalSystem.syncNow(player(s));
                check(LandingProbe.draws.get()>0,"Missing airborne mob draws");
                check(LandingProbe.packets.get()>=24 && LandingProbe.steps.get()>0,"Missing packet or physics samples");
                System.out.println("PERF_PASS herd=12 physicsSteps="+LandingProbe.steps+" physicsNs="+LandingProbe.physicsNs
                        +" mobDraws="+LandingProbe.draws+" mobSubmitNs="+LandingProbe.submitNs
                        +" gorePackets="+LandingProbe.packets+" payloadBytes="+LandingProbe.bytes);
            });
            context.waitTicks(24);
            server.runOnServer(s->{
                var state=tissue(s,null);
                check(state[BodyPart.LEFT_ARM.ordinal()]<=26,"Early treatment ignored");
                check(state[BodyPart.RIGHT_ARM.ordinal()]>=181,"Established tissue damage disappeared");
                check(state[BodyPart.values().length]!=0,"Missing organ damage");
            });
            context.runOnClient(c->c.gui.setScreen(new Scene(-2)));
            context.waitTicks(3);
            context.takeScreenshot("injured");
            context.runOnClient(c->c.gui.setScreen(null));
        }
        try(var reopened=saved.open()){
            context.waitFor(c->c.player!=null&&c.gui.screen()==null&&setting().equals("REALISTIC"),400);
            reopened.getServer().runOnServer(s->{
                int[] state=tissue(s,null);
                check(state[BodyPart.RIGHT_ARM.ordinal()]>=181 && state[BodyPart.values().length]!=0,
                        "Lost injuries while reopening save");
                ServerMedicalSystem.healFully(player(s));
                check(java.util.Arrays.stream(tissue(s,null)).sum()==0,"Tissue state survived full recovery");
            });
            System.out.println("GORE_WORLD_PASS owner, isolation, flight, treatment, tissue save/reload");
        }
    }
}
