package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.Falls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class ElytraMixin {
    @Inject(method="tryToStartFallFlying",at=@At("HEAD"),cancellable=true)
    private void nsfwaddon$glide(CallbackInfoReturnable<Boolean> ci){
        if((Object)this instanceof ServerPlayer p&&Falls.locked(p))ci.setReturnValue(false);
    }
}
