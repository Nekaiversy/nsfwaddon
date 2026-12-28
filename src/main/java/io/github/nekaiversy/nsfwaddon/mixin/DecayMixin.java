package io.github.nekaiversy.nsfwaddon.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.safedecimal.decayingaftermath.client.RagMobMesh;
import io.github.safedecimal.decayingaftermath.ragdola.RagClient;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=RagMobMesh.class,remap=false)
abstract class DecayMixin {
    @ModifyArg(method="submit",index=6,at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private static int nsfwaddon$decay(int rgba,@Local(argsOnly=true) EntityRenderState state){
        var draw=state.getData(RagClient.DRAW);
        if(draw==null||draw.tint()==0xffffff)return rgba;
        int tint=draw.tint(),result=rgba&0xff000000;
        for(int shift=0;shift<24;shift+=8)result|=(((rgba>>shift)&255)*((tint>>shift)&255)/255)<<shift;
        return result;
    }
}
