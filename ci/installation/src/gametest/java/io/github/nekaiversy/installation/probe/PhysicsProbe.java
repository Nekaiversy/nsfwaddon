package io.github.nekaiversy.installation.probe;

import io.github.nekaiversy.installation.LandingProbe;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=io.github.safedecimal.decayingaftermath.ragdola.RagPhysics.class,remap=false)
abstract class PhysicsProbe {
    @Unique private long installation$start;
    @Inject(method="step",at=@At("HEAD"))
    private void installation$before(CallbackInfo ci){installation$start=System.nanoTime();}
    @Inject(method="step",at=@At("RETURN"))
    private void installation$after(CallbackInfo ci){
        LandingProbe.physicsNs.addAndGet(System.nanoTime()-installation$start);
        LandingProbe.steps.incrementAndGet();
    }
}
