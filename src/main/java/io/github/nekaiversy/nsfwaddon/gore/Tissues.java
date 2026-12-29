package io.github.nekaiversy.nsfwaddon.gore;

import io.github.safedecimal.decayingaftermath.anatomy.*;
import io.github.safedecimal.decayingaftermath.medical.*;
import io.github.safedecimal.decayingaftermath.ragdola.*;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;

public final class Tissues {
    // Values do not retain the weak keys. A new medical body starts with healthy circulation.
    private static final Map<BodyModel,Tissues> active=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<LivingEntity> severed=Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<RagBody,Long> born=new WeakHashMap<>();
    public static void remember(LivingEntity entity,RagBody body){
        if(body!=null && body.dead() && "flesh".equals(Anatomy.material(entity)))
            born.put(body,entity.level().getGameTime());
    }
    public static void syncAge(RagBody body,ServerPlayer viewer,long now){
        Long start=born.get(body);
        if(start!=null)new GoreEvent(GoreEvent.AGE,body.id(),(int)Math.clamp(now-start,0,1000000),0,0,0,0).send(viewer);
    }
    private final int[] time=new int[BodyPart.values().length];
    private int holes,remaining,cut,previous;
    public static Tissues of(BodyModel body){return active.computeIfAbsent(body,k->new Tissues());}
    public static int progress(int seconds,boolean ischemic,boolean treated){
        if(seconds>=180)return Math.min(360,seconds+1);
        if(treated)return Math.max(0,seconds-4);
        return Math.clamp(seconds+(ischemic?1:-2),0,360);
    }
    public static int stage(int seconds){return seconds>=300?4:seconds>=180?3:seconds>=75?2:seconds>=20?1:0;}
    public int[] save(){
        var a=Arrays.copyOf(time,time.length+3);
        a[time.length]=holes;a[time.length+1]=remaining;a[time.length+2]=cut;
        return a;
    }
    public void load(int[] a){
        if(a.length!=time.length+3)return;
        for(int i=0;i<time.length;i++)time[i]=Math.clamp(a[i],0,360);
        holes=a[time.length]&511;remaining=Math.clamp(a[time.length+1],0,300);cut=Math.clamp(a[time.length+2],0,100);
    }
    public void penetrate(TorsoRegion region){
        if(region!=TorsoRegion.LEFT_ABDOMEN&&region!=TorsoRegion.RIGHT_ABDOMEN)return;
        boolean left=region==TorsoRegion.LEFT_ABDOMEN;
        for(var organ:new OrganType[]{left?OrganType.LEFT_KIDNEY:OrganType.RIGHT_KIDNEY,
                left?OrganType.STOMACH:OrganType.LIVER,OrganType.INTESTINES})holes|=1<<organ.ordinal();
    }
    public static void register(){
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register((old,p,alive)->{
            if(alive && ServerMedicalSystem.get(old).mode()!=BodySnapshot.Mode.DEAD){
                var state=active.get(ServerMedicalSystem.get(old));
                if(state!=null)of(ServerMedicalSystem.get(p)).load(state.save());
            }else reset(p);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(!GoreRules.level(server).detailed())return;
            for(var p:server.getPlayerList().getPlayers()){
                if(!p.isAlive()||p.isSpectator()||p.isCreative()||!ServerMedicalSystem.isReady(p)
                        ||io.github.safedecimal.decayingaftermath.server.ServerAftermathSystem.active(p))continue;
                var model=ServerMedicalSystem.get(p);
                if(model.mode()!=BodySnapshot.Mode.DEAD)of(model).tick(p,model);
            }
        });
    }
    private void tick(ServerPlayer p,BodyModel model){
        boolean full=GoreRules.level(p)==GoreLevel.REALISTIC;
        if(full&&remaining>0){
            separate(p);
            if(--remaining==0){severed.add(p);model.kill();return;}
        }
        if(p.tickCount%20!=0)return;
        var b=model.snapshot();
        int mask=0;
        for(var organ:OrganType.values())if(b.survival().organs().health(organ)>=.999f)holes&=~(1<<organ.ordinal());
        if(full)for(var part:BodyPart.values()){
            var wound=b.part(part);
            int i=part.ordinal();
            boolean poor=wound.tourniquet()||wound.integrity()<.3f&&(wound.openWound()
                    ||wound.infection()>.25f||b.blood()<.38f||wound.coldInjury());
            boolean care=!wound.tourniquet()&&(wound.disinfected()||wound.bandaged()&&wound.bleeding()<.02f);
            time[i]=wound.amputated()?0:progress(time[i],poor,care);
            int stage=stage(time[i]);
            mask|=stage<<(i*3);
            if(stage>=2)((BodyAccess)(Object)model).nsfwaddon$necrosis(i,stage);
            if(stage>=4)model.contaminateWound(part,.006f);
            if(part==BodyPart.TORSO&&remaining==0)cut=Math.max(0,cut-(care?6:1));
        }
        int packed=mask|(holes<<18);
        if(packed!=previous||p.tickCount%100==0){
            previous=packed;
            var e=new GoreEvent(GoreEvent.TISSUE,p.getId(),mask,holes,0,0,0);
            e.send(p);for(var watcher:PlayerLookup.tracking(p))if(watcher!=p)e.send(watcher);
        }
    }
    private static void separate(ServerPlayer p){
        if(RagWorld.live(p)==null && RagWorld.fall(p)>0)
            ((SplitBody)(Object)RagWorld.live(p)).nsfwaddon$automatic();
        split(RagWorld.live(p));
    }
    public static boolean terminal(ServerPlayer p){
        var state=active.get(ServerMedicalSystem.get(p));
        return state!=null&&state.remaining>0&&GoreRules.level(p)==GoreLevel.REALISTIC;
    }
    public static void impact(LivingEntity e,DamageSource source,float damage,Impact impact){
        if(!(e.level() instanceof ServerLevel level)||GoreRules.level(level.getServer())!=GoreLevel.REALISTIC
                ||!"flesh".equals(Anatomy.material(e))||impact.segment().part()!=BodyPart.TORSO)return;
        boolean blast=source.is(DamageTypeTags.IS_EXPLOSION);
        var attacker=source.getEntity();
        boolean blade=attacker instanceof LivingEntity living&&(living.getMainHandItem().is(net.minecraft.tags.ItemTags.AXES)
                ||living.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS));
        if(!(blade||blast)||damage<6)return;
        if(e instanceof ServerPlayer p){
            var m=ServerMedicalSystem.get(p);
            var state=of(m);
            if(state.remaining>0)return;
            state.cut+=Math.round(damage*(blast?6:4));
            if(state.cut<100)return;
            var b=m.snapshot();
            if(b.mode()!=BodySnapshot.Mode.DEAD){
                state.remaining=Trauma.terminalTicks(b.blood(),b.oxygen());
                separate(p);
            }
        }else if(damage<16)return;
        if(!(e instanceof ServerPlayer))severed.add(e);
        else if(ServerMedicalSystem.get((ServerPlayer)e).mode()==BodySnapshot.Mode.DEAD)severed.add(e);
        for(var body:RagWorld.bodies(level))if(body.dead()&&body.appearance().entity()==e.getId()
                &&body.owner().equals(e.getUUID()))split(body);
    }
    public static void reset(ServerPlayer player){
        severed.remove(player);
        Totems.clear(player);
        active.remove(ServerMedicalSystem.get(player));
        var clear=new GoreEvent(GoreEvent.TISSUE,player.getId(),0,0,0,0,0);
        clear.send(player);
        for(var watcher:PlayerLookup.tracking(player))if(watcher!=player)clear.send(watcher);
    }
    public static void death(LivingEntity e,RagBody body){
        remember(e,body);
        if(severed.remove(e)||e instanceof ServerPlayer p&&terminal(p))split(body);
    }
    public static void split(RagBody body){
        if(body!=null&&body.physics()!=null)((SplitBody)(Object)body).nsfwaddon$split();
    }
}
