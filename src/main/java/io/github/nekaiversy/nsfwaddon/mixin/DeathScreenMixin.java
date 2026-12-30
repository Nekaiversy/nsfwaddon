package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.client.TotemBreak;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Abjection skips its final medical overlay on DeathScreen. Keep the custom
 * realistic totem break visible above that screen instead of dropping it. */
@Mixin(DeathScreen.class)
abstract class DeathScreenMixin {
    @Inject(method="extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",at=@At("TAIL"))
    private void nsfwaddon$totem(GuiGraphicsExtractor g,CallbackInfo ci){
        TotemBreak.drawOverDeathScreen(g);
    }
}
