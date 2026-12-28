package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.Totems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class VanillaTotemMixin {
    @Inject(method="checkTotemDeathProtection",at=@At("HEAD"),cancellable=true)
    private void nsfwaddon$guard(DamageSource s,CallbackInfoReturnable<Boolean> ci){
        if((Object)this instanceof ServerPlayer p){
            Boolean result=Totems.handle(p,s);
            if(result!=null)ci.setReturnValue(result);
        }
    }
}
