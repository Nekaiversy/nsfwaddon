package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.Tissues;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ServerMedicalSystem.class,remap=false)
abstract class PersistenceMixin {
    @Inject(method="resetFully",at=@At("HEAD"))
    private static void nsfwaddon$reset(ServerPlayer p,boolean announce,CallbackInfo ci){Tissues.reset(p);}
    @Inject(method="save",at=@At("TAIL"))
    private static void nsfwaddon$save(ServerPlayer p,ValueOutput output,CallbackInfo ci){
        output.putIntArray("nsfwaddon_tissue_v1",Tissues.of(ServerMedicalSystem.get(p)).save());
    }
    @Inject(method="load",at=@At("TAIL"))
    private static void nsfwaddon$load(ServerPlayer p,ValueInput input,CallbackInfo ci){
        input.getIntArray("nsfwaddon_tissue_v1").ifPresent(a->Tissues.of(ServerMedicalSystem.get(p)).load(a));
    }
}
