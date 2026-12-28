package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.SplitBody;
import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import io.github.safedecimal.decayingaftermath.ragdola.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import org.spongepowered.asm.mixin.*;

@Mixin(value=RagBody.class,remap=false)
abstract class RagBodyMixin implements SplitBody {
    @Shadow @Mutable @Final private RagPhysics physics;
    @Shadow private RagBody.Appearance look;
    @Shadow private boolean manual;
    @Override public void nsfwaddon$automatic(){manual=false;}
    @Shadow abstract void updateAppearance(RagBody.Appearance next);
    @Unique private boolean nsfwaddon$divided;
    @Override public void nsfwaddon$split(){
        if(nsfwaddon$divided||physics==null)return;
        var parts=new ArrayList<>(physics.segments());
        int index=-1;
        for(int i=0;i<parts.size();i++){
            var s=parts.get(i);
            if(s.parent()>=0&&(s.name().equals("upper_torso")||!look.player()&&s.part()==io.github.safedecimal.decayingaftermath.medical.BodyPart.TORSO)){
                index=i;break;
            }
        }
        if(index<0)return;
        var upper=parts.get(index);
        var lower=parts.get(upper.parent());
        parts.set(index,upper.reparent(-1));
        physics=new RagPhysics(parts,Vec3.ZERO);
        nsfwaddon$divided=true;
        updateAppearance(look);
        Vec3 motion=upper.rotate(new Vec3(.12,.05,.17));
        physics.impulse(upper.center(),motion);
        physics.impulse(lower.center(),motion.scale(-1));
    }
}
