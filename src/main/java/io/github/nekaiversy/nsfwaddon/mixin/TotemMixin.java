package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.Totems;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=ServerMedicalSystem.class,remap=false)
abstract class TotemMixin {
    @Inject(method="tryBodyTotem",at=@At("HEAD"),cancellable=true)
    private static void nsfwaddon$protect(ServerPlayer p,DamageSource s,CallbackInfoReturnable<Boolean> ci){
        Boolean result=Totems.handle(p,s);
        if(result!=null)ci.setReturnValue(result);
    }
}
