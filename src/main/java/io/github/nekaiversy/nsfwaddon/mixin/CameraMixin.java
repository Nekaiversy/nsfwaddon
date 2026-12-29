package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.client.FallView;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Camera.class,priority=900)
abstract class CameraMixin {
    @Shadow @Final private static Vector3fc FORWARDS, UP, LEFT;
    @Shadow @Final private Vector3f forwards, up, left;
    @Shadow private int matrixPropertiesDirty;

    @Inject(method="update(Lnet/minecraft/client/DeltaTracker;)V",at=@At(value="INVOKE",
            target="Lnet/minecraft/client/Camera;prepareCullFrustum()V"))
    private void nsfwaddon$head(DeltaTracker delta,CallbackInfo ci){
        var rotation=((Camera)(Object)this).rotation();
        if(!FallView.camera(rotation,delta.getGameTimeDeltaPartialTick(false)))return;
        // Match Camera.setRotation, preserving roll for audio, fog and culling as well as the image.
        FORWARDS.rotate(rotation,forwards);
        UP.rotate(rotation,up);
        LEFT.rotate(rotation,left);
        matrixPropertiesDirty|=3;
    }
}
