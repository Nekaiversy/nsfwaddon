package io.github.nekaiversy.nsfwaddon.gore;

import io.github.safedecimal.decayingaftermath.anatomy.*;
import io.github.safedecimal.decayingaftermath.medical.*;
import io.github.safedecimal.decayingaftermath.ragdola.*;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public final class Falls {
    private static final Map<ServerPlayer,Falls> states=new WeakHashMap<>();
    private static final Map<BodyModel,Falls> contacts=new WeakHashMap<>();
    private Vec3 last;
    private double peak;
    private int ticks,stage;
    private float angle,axis,arms,speed;
    private boolean againstWall;
    private boolean locked;
    private BodyPart contact;
    private Falls(ServerPlayer p){
        last=p.position();peak=p.getY()+Math.max(0,p.fallDistance);
    }
    public static void register(){
        ServerTickEvents.START_SERVER_TICK.register(server->{
            for(var player:server.getPlayerList().getPlayers()) tick(player);
        });
    }
    private static void tick(ServerPlayer p){
        var difficulty=GoreRules.level(p);
        boolean exempt=!difficulty.detailed()||p.isCreative()||p.isSpectator()||!p.isAlive()||p.isPassenger()
                ||p.getAbilities().flying||p.isFallFlying()||p.onClimbable()||p.isInWater()||p.isInLava()
                ||p.hasEffect(MobEffects.SLOW_FALLING)||p.hasEffect(MobEffects.LEVITATION);
        var old=states.get(p);
        var rag=RagWorld.live(p);
        if(exempt||p.onGround()||rag!=null&&(old==null||!old.locked)||old!=null&&old.locked&&rag==null){
            if(old!=null)old.stop(p);
            return;
        }
        var f=states.computeIfAbsent(p,Falls::new);
        if(rag!=null){
            if(difficulty!=GoreLevel.REALISTIC){f.stop(p);return;}
            f.contact=lowest(rag.segments());return;
        }
        var delta=p.position().subtract(f.last);
        if(delta.lengthSqr()>36){f.stop(p);return;}
        f.last=p.position();
        if(delta.y>0){f.peak=p.getY();f.ticks=0;}
        double drop=Math.max(f.peak-p.getY(),p.fallDistance);
        int next=difficulty.stage(drop,++f.ticks);
        if(next==0){if(f.stage!=0)f.stop(p);return;}
        var model=ServerMedicalSystem.get(p);
        if(f.stage==0){
            f.axis=(float)(delta.horizontalDistance()>.035?Math.atan2(-delta.x,delta.z):Math.toRadians(p.getYRot())+.3);
            contacts.put(model,f);
        }
        f.stage=next;
        double limp=1-model.snapshot().part(BodyPart.TORSO).integrity();
        float target=Tumble.angularSpeed(next,delta.horizontalDistance(),p.getXRot()/90.,limp);
        // A wall arrests the forward turn. Keep the reflected velocity as the body slides.
        if(p.horizontalCollision&&!f.againstWall)f.speed*=-.65f;
        f.againstWall=p.horizontalCollision;
        f.speed+=((f.againstWall?0:target)-f.speed)*(f.againstWall?.12f:.48f);
        f.speed*=1-.011f*Math.min(4,Math.abs(delta.y));
        f.angle+=f.speed;
        f.arms=Math.min(1,f.arms+.23f)*(float)(1.06+.29*Math.sin(f.ticks*.52));
        var pose=pose(p,Anatomy.rest(p));
        f.contact=lowest(pose);
        if(difficulty.locked(drop,f.ticks)){
            var velocity=p.getDeltaMovement();
            p.setDeltaMovement(delta);
            if(RagWorld.fall(p)>0){
                var body=RagWorld.live(p);
                f.locked=true;
                // This is not a player-requested prone pose. Let Abjection check support,
                // headroom and injuries before it returns control after landing.
                ((SplitBody)(Object)body).nsfwaddon$automatic();
                launch(body,f.axis,f.speed);
            }else p.setDeltaMovement(velocity);
        }
        f.send(p);
    }
    private static void launch(RagBody body,float axis,float speed){
        // Tangential velocities around the skeleton centroid. The solver shares 30%
        // of each impulse with every other bone, so cancel the common translation.
        var parts=body.segments();
        Vec3 center=Vec3.ZERO;
        for(var part:parts)center=center.add(part.center());
        center=center.scale(1.0/parts.size());
        var omega=new Vec3(Math.cos(axis),0,Math.sin(axis)).scale(Math.min(.38,.155+speed)/.7);
        for(var part:parts){
            var velocity=omega.cross(part.center().subtract(center));
            body.physics().impulse(part.center(),velocity);
        }
    }
    private void send(ServerPlayer p){
        var packet=new GoreEvent(GoreEvent.FALL,p.getId(),stage,locked?1:0,angle,axis,arms);
        packet.send(p);
        for(var observer:PlayerLookup.tracking(p))if(observer!=p && (stage==0||!p.isInvisibleTo(observer)))packet.send(observer);
    }
    private void stop(ServerPlayer p){
        states.remove(p);
        if(stage!=0){stage=0;locked=false;send(p);contacts.remove(ServerMedicalSystem.get(p));}
    }
    public static boolean locked(ServerPlayer p){var f=states.get(p);return f!=null&&f.locked;}
    public static List<Segment> pose(ServerPlayer p,List<Segment> pose){
        var f=states.get(p);
        return f==null||f.stage==0||f.locked?pose:Tumble.pose(pose,f.angle,f.axis,f.arms);
    }
    private static BodyPart lowest(List<Segment> list){
        return list.stream().min(Comparator.comparingDouble(s->s.bounds().minY)).map(Segment::part).orElse(null);
    }
    public static BodyPart contact(BodyModel model){
        var f=contacts.get(model);
        return f==null?null:f.contact;
    }
}
