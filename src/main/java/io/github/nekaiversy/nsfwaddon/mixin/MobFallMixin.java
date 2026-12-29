package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.MobFalls;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
abstract class MobFallMixin {
    @Inject(method="tick",at=@At("TAIL"))
    private void nsfwaddon$fall(CallbackInfo ci){
        MobFalls.tick((Mob)(Object)this);
    }
}
