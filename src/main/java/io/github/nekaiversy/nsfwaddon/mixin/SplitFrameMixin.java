package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import io.github.safedecimal.decayingaftermath.medical.BodyPart;
import io.github.safedecimal.decayingaftermath.ragdola.RagWorld;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Abjection 0.4.91 expects a tree. A severed torso has two roots. Only the
 * parent check needs an attachment point, the received pose keeps both roots. */
@Mixin(value=RagWorld.class,remap=false)
abstract class SplitFrameMixin {
    @WrapOperation(method="receive",at=@At(value="INVOKE",
            target="Lio/github/safedecimal/decayingaftermath/anatomy/Segment;parent()I"))
    private static int nsfwaddon$torsoParent(Segment segment, Operation<Integer> original,
                                              @Local ArrayList<Segment> parts) {
        int parent=original.call(segment);
        if(parent!=-1 || parts.isEmpty() || segment.part()!=BodyPart.TORSO)return parent;
        if(parts.getFirst().name().equals("lower_torso")
                && (parts.size()!=1 || !segment.name().equals("upper_torso")))return parent;
        for(int i=1;i<parts.size();i++)if(parts.get(i).parent()<0)return parent;
        return 0;
    }
}
