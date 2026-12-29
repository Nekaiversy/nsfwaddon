package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.nekaiversy.nsfwaddon.client.FallView;
import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import io.github.safedecimal.decayingaftermath.blooda.BloodaClient;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keep skin wounds and drops in the rotating local frame until the ragdoll takes over. */
@Mixin(value=BloodaClient.class,remap=false)
abstract class AirWoundMixin {
    @WrapOperation(method={"extract","drip"},at=@At(value="INVOKE",
            target="Lio/github/safedecimal/decayingaftermath/anatomy/Anatomy;rest(Lnet/minecraft/world/entity/LivingEntity;F)Ljava/util/List;"))
    private static List<Segment> nsfwaddon$pose(LivingEntity e,float partial,Operation<List<Segment>> rest){
        var pose=rest.call(e,partial);
        return FallView.turning(e)?FallView.pose(e,pose,partial):pose;
    }
}
