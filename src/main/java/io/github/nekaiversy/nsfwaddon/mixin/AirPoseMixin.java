package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.nekaiversy.nsfwaddon.gore.Falls;
import io.github.safedecimal.decayingaftermath.anatomy.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=Anatomy.class,remap=false)
abstract class AirPoseMixin {
    @ModifyReturnValue(method="pose",at=@At("RETURN"))
    private static List<Segment> nsfwaddon$air(List<Segment> original,LivingEntity entity){
        if(entity instanceof net.minecraft.world.entity.Mob mob && !mob.level().isClientSide())
            return io.github.nekaiversy.nsfwaddon.gore.MobFalls.pose(mob,original);
        return entity instanceof ServerPlayer p?Falls.pose(p,original):original;
    }
}
