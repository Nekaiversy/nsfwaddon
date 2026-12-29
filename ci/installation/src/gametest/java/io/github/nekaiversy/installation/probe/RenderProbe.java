package io.github.nekaiversy.installation.probe;

import io.github.nekaiversy.installation.LandingProbe;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=io.github.safedecimal.decayingaftermath.client.RagMobMesh.class,remap=false)
abstract class RenderProbe {
    @Unique private static long installation$start;
    @Inject(method="submit",at=@At("HEAD"))
    private static void installation$before(CallbackInfoReturnable<Boolean> ci){
        installation$start=LandingProbe.measure?System.nanoTime():0;
    }
    @Inject(method="submit",at=@At("RETURN"))
    private static void installation$after(CallbackInfoReturnable<Boolean> ci){
        if(installation$start==0||!ci.getReturnValue())return;
        LandingProbe.submitNs.addAndGet(System.nanoTime()-installation$start);
        LandingProbe.draws.incrementAndGet();
    }
}
