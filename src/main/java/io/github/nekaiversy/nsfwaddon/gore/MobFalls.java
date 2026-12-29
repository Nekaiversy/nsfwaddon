package io.github.nekaiversy.nsfwaddon.gore;

import io.github.safedecimal.decayingaftermath.anatomy.Anatomy;
import io.github.safedecimal.decayingaftermath.anatomy.MobInjuries;
import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;

/** Use each ground mob's own rig. Vanilla owns travel and the single damage event. */
public final class MobFalls {
    private static final Map<Mob,MobFalls> active=new WeakHashMap<>();
    private final float axis,inertia;
    private float angle,spin;

    private MobFalls(Mob mob){
        var v=mob.getDeltaMovement();
        axis=(float)(v.horizontalDistance()>.035?Math.atan2(-v.x,v.z):Math.toRadians(mob.getYRot())+.3);
        inertia=(float)Math.clamp(Math.sqrt(Anatomy.mass(mob))*
                (.55+.3*mob.getBbHeight()+.15*mob.getBbWidth()),.65,2.5);
    }
    public static void tick(Mob mob){
        if(!(mob.level() instanceof ServerLevel level))return;
        if(mob.onGround() && active.isEmpty())return;
        int stage=mob.onGround()||mob.fallDistance<6?0:GoreRules.level(level.getServer()).stage(mob.fallDistance,20);
        if(stage==0||!mob.isAlive()||mob.isPassenger()||mob.isNoGravity()||mob.isFallFlying()||
                mob.isInWater()||mob.isInLava()||mob.onClimbable()||mob.hasEffect(MobEffects.SLOW_FALLING)
                ||mob.hasEffect(MobEffects.LEVITATION)||!(mob.getNavigation() instanceof GroundPathNavigation)){
            if(active.remove(mob)!=null)send(mob,0,0,0);
            return;
        }
        var f=active.computeIfAbsent(mob,MobFalls::new);
        float target=Tumble.angularSpeed(stage,mob.getDeltaMovement().horizontalDistance(),
                mob.getXRot()/90.,MobInjuries.injured(mob)?.5:0)/f.inertia;
        f.spin=mob.horizontalCollision?-.25f*f.spin:Math.min(.39f,f.spin*.57f+target*.43f);
        f.angle+=f.spin;
        send(mob,stage,f.angle,f.axis);
    }
    private static void send(Mob mob,int stage,float angle,float axis){
        var e=new GoreEvent(GoreEvent.FALL,mob.getId(),stage,0,angle,axis,0);
        for(var observer:PlayerLookup.tracking(mob))if(!mob.isInvisibleTo(observer))e.send(observer);
    }
    public static List<Segment> pose(Mob mob,List<Segment> parts){
        var f=active.get(mob);
        return f==null?parts:Tumble.pose(parts,f.angle,f.axis,0);
    }
}
