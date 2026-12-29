package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.nekaiversy.nsfwaddon.gore.*;
import io.github.safedecimal.decayingaftermath.anatomy.Impact;
import io.github.safedecimal.decayingaftermath.blooda.Blooda;
import io.github.safedecimal.decayingaftermath.medical.BodyPart;
import io.github.safedecimal.decayingaftermath.ragdola.RagBody;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Blooda.class,remap=false)
abstract class TraumaMixin {
    @ModifyExpressionValue(method="hurt",at=@At(value="INVOKE",target="Lio/github/safedecimal/decayingaftermath/anatomy/Anatomy;impact(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Lio/github/safedecimal/decayingaftermath/anatomy/Impact;"))
    private static Impact nsfwaddon$local(Impact hit,LivingEntity entity,DamageSource source,float damage){
        Tissues.impact(entity,source,damage,hit);return hit;
    }
    @Inject(method="severed",at=@At("HEAD"))
    private static void nsfwaddon$fragment(LivingEntity entity,BodyPart part,Impact wound,RagBody body,float share,CallbackInfo ci){
        Tissues.remember(entity,body);
    }
    @Inject(method="death",at=@At("HEAD"))
    private static void nsfwaddon$dead(LivingEntity entity,RagBody body,CallbackInfo ci){Tissues.death(entity,body);}
    @Inject(method="cutCorpse",at=@At(value="INVOKE",
            target="Lio/github/safedecimal/decayingaftermath/anatomy/Impact;segment()Lio/github/safedecimal/decayingaftermath/anatomy/Segment;"))
    private static void nsfwaddon$cut(ServerPlayer p,RagBody body,Impact hit,CallbackInfo ci){
        if(GoreRules.level(p)==GoreLevel.REALISTIC&&hit.segment().part()==BodyPart.TORSO)Tissues.split(body);
    }
}
