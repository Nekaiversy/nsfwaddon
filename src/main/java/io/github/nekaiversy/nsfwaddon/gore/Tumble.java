package io.github.nekaiversy.nsfwaddon.gore;

import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import io.github.safedecimal.decayingaftermath.medical.*;
import java.util.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class Tumble {
    private Tumble(){}
    public static float angularSpeed(int stage,double speed,double lean,double impairment){
        double inertia=stage<3?1.35:.86;
        double momentum=.15+.30*Math.min(.6,speed)+.065*Math.abs(lean)+.05*impairment;
        return (float)Math.min(.39,momentum*(stage==1?.48:stage==2?1.04:1.46)/inertia);
    }
    public static List<Segment> pose(List<Segment> parts,float turn,float axis,float spread){
        if(parts.isEmpty())return parts;
        Vec3 sum=Vec3.ZERO;
        double mass=0;
        for(var s:parts){
            var h=s.half();double volume=h.x*h.y*h.z;
            sum=sum.add(s.center().scale(volume));mass+=volume;
        }
        if(mass<1e-8)return parts;
        Vec3 com=sum.scale(1/mass);
        Quaternionf spin=new Quaternionf().rotationAxis(turn,(float)Math.cos(axis),0,(float)Math.sin(axis));
        Segment pivot=parts.getFirst().moved(com,spin);
        var posed=new ArrayList<Segment>(parts.size());
        Vec3 shoulder=null;Quaternionf lift=null;
        for(var s:parts){
            Vec3 point=s.center();Quaternionf q=new Quaternionf(s.rotation());
            if(s.part().isArm()){
                if(s.name().endsWith("upper_arm")){
                    shoulder=s.toWorld(new Vec3(0,s.half().y,0));
                    float side=s.part()==BodyPart.LEFT_ARM?1:-1;
                    lift=new Quaternionf(q).rotateZ(side*spread).rotateX(-.38f*spread)
                            .mul(new Quaternionf(q).conjugate());
                }
                if(shoulder!=null){
                    point=s.moved(shoulder,lift).toWorld(point.subtract(shoulder));
                    q.premul(lift);
                }
            }else shoulder=null;
            posed.add(s.moved(pivot.toWorld(point.subtract(com)),q.premul(spin)));
        }
        return posed;
    }
    public static List<FallTrauma.Hit> redirect(List<FallTrauma.Hit> hits,BodyPart contact){
        if(contact==null||hits.isEmpty()||hits.stream().noneMatch(h->h.part()==contact))return hits;
        float total=0;
        for(var hit:hits)total+=hit.amount();
        float amount=total;
        // Feet-first landings keep the leg budget. Bias it towards the foot that touched first.
        if(contact.isLeg()){
            float legs=(float)hits.stream().filter(h->h.part().isLeg()).mapToDouble(FallTrauma.Hit::amount).sum();
            return hits.stream().map(h->!h.part().isLeg()?h:
                    new FallTrauma.Hit(h.part(),legs*(h.part()==contact?.68f:.32f),h.kind())).toList();
        }
        return hits.stream().map(h->new FallTrauma.Hit(h.part(),h.amount()*.56f+
                (h.part()==contact?amount*.44f:0),h.part()==contact&&amount>8?DamageKind.FALL_IMPACT:h.kind())).toList();
    }
}
