package io.github.nekaiversy.installation.probe;

import io.github.nekaiversy.installation.LandingProbe;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=io.github.safedecimal.decayingaftermath.client.MedicalClient.class,remap=false)
abstract class PulseClock {
    @Inject(method="beatPhase",at=@At("HEAD"),cancellable=true)
    private static void installation$phase(CallbackInfoReturnable<Double> ci){
        if(LandingProbe.phase>=0)ci.setReturnValue(LandingProbe.phase);
    }
}
