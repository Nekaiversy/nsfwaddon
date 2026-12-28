package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.nekaiversy.nsfwaddon.client.FallView;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class InputMixin {
    @ModifyReturnValue(method="modifyInput",at=@At("RETURN"))
    private Vec2 nsfwaddon$control(Vec2 movement){return FallView.control(movement);}
}
