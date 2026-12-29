package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.nekaiversy.nsfwaddon.gore.*;
import io.github.safedecimal.decayingaftermath.ragdola.RagWorld;
import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=RagWorld.class,remap=false)
abstract class FallMixin {
    @org.spongepowered.asm.mixin.injection.Inject(method="stand",at=@At("HEAD"),cancellable=true)
    private static void nsfwaddon$prone(ServerPlayer p,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        if(Tissues.terminal(p))ci.cancel();
    }
    @ModifyExpressionValue(method="spawn(Lnet/minecraft/world/entity/LivingEntity;ZLjava/util/List;Lnet/minecraft/world/phys/Vec3;)Lio/github/safedecimal/decayingaftermath/ragdola/RagBody;",
            at=@At(value="INVOKE",target="Lio/github/safedecimal/decayingaftermath/anatomy/Anatomy;rest(Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/List;"))
    private List<Segment> nsfwaddon$launch(List<Segment> original,LivingEntity entity,boolean dead,List<Segment> prior,Vec3 velocity){
        if(prior==null && entity instanceof net.minecraft.world.entity.Mob mob)
            return MobFalls.pose(mob,original);
        return prior==null&&entity instanceof ServerPlayer p?Falls.pose(p,original):original;
    }
}
