package io.github.nekaiversy.installation.probe;

import io.github.nekaiversy.installation.LandingProbe;
import io.github.safedecimal.decayingaftermath.medical.BodyModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=BodyModel.class,remap=false)
abstract class ImpactCounter {
    @Inject(method="fall",at=@At("HEAD"))
    private void installation$count(float damage,CallbackInfo ci){
        if(damage>0)LandingProbe.calls.incrementAndGet();
    }
}
