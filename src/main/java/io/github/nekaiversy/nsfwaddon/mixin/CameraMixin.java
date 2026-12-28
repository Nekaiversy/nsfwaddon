package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.client.FallView;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Camera.class,priority=900)
abstract class CameraMixin {
    @Inject(method="update(Lnet/minecraft/client/DeltaTracker;)V",at=@At(value="INVOKE",
            target="Lnet/minecraft/client/Camera;prepareCullFrustum()V"))
    private void nsfwaddon$head(DeltaTracker delta,CallbackInfo ci){
        FallView.camera(((Camera)(Object)this).rotation(),delta.getGameTimeDeltaPartialTick(false));
    }
}
