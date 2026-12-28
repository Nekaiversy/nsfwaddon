package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.gore.*;
import io.github.safedecimal.decayingaftermath.medical.*;
import org.spongepowered.asm.mixin.*;

@Mixin(value=BodyModel.class,remap=false)
abstract class BodyMixin implements BodyAccess {
    @Shadow private float blood, oxygen, energy, bpm, brainHealth;
    @Shadow private int cardiacTicks, dyingTicks, wakeTicks, lastStandingTicks, stableTicks, cprSupportTicks;
    @Shadow private boolean lastStandingRecovery, voluntarySleeping;
    @Shadow private BodySnapshot.Mode mode;
    @Shadow @Final private float[] integrity;
    @Shadow @Final private BleedProfile[] bleeding;
    @Shadow @Final private BleedProfile[] suppressedBleeding;
    @Shadow private SurvivalModel survival;
    @Shadow private void reconcileBlood(){throw new AssertionError();}

    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method="lambda$fall$0",at=@org.spongepowered.asm.mixin.injection.At(
            value="INVOKE",target="Lio/github/safedecimal/decayingaftermath/medical/FallTrauma;hits(F)Ljava/util/List;"))
    private java.util.List<FallTrauma.Hit> nsfwaddon$impact(java.util.List<FallTrauma.Hit> hits){
        return Tumble.redirect(hits,Falls.contact((BodyModel)(Object)this));
    }

    @Override public void nsfwaddon$necrosis(int index,int stage){
        float cap=stage==2?.4f:stage==3?.19f:.09f;
        integrity[index]=Math.min(integrity[index],cap);
    }
    @org.spongepowered.asm.mixin.injection.Inject(method="damage(Lio/github/safedecimal/decayingaftermath/medical/BodyPart;FLio/github/safedecimal/decayingaftermath/medical/DamageKind;Lio/github/safedecimal/decayingaftermath/medical/TorsoRegion;I)V",
            at=@org.spongepowered.asm.mixin.injection.At("TAIL"))
    private void nsfwaddon$puncture(BodyPart part,float amount,DamageKind kind,TorsoRegion region,int site,
                                    org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        if(part==BodyPart.TORSO&&kind==DamageKind.PUNCTURE&&amount>=4)Tissues.of((BodyModel)(Object)this).penetrate(region);
    }
    // Restore the same medical body in place so internal wounds, amputations, drains and timers survive.
    @Override public void nsfwaddon$rescue(){
        blood=Trauma.floor(blood,.25f);
        oxygen=Trauma.floor(oxygen,.30f);
        energy=Trauma.floor(energy,.20f);
        brainHealth=Trauma.floor(brainHealth,.35f);
        for(var part:BodyPart.values()){
            int i=part.ordinal();
            if(part.isVital()) integrity[i]=Trauma.floor(integrity[i],.15f);
            bleeding[i]=bleeding[i].scale(.75f);
            suppressedBleeding[i]=suppressedBleeding[i].scale(.75f);
        }
        mode=BodySnapshot.Mode.UNCONSCIOUS;
        cardiacTicks=wakeTicks=lastStandingTicks=stableTicks=cprSupportTicks=0;
        dyingTicks=-1;
        voluntarySleeping=lastStandingRecovery=false;
        bpm=85;
        var organs=survival.organs();
        if(organs.health(OrganType.HEART)<.15f)organs.setHealth(OrganType.HEART,.15f);
        reconcileBlood();
        survival.mental().onNearDeath(.25f);
    }
}
