package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.client.*;
import io.github.nekaiversy.nsfwaddon.gore.GoreLevel;
import io.github.safedecimal.decayingaftermath.client.MedicalOrganOverlay;
import io.github.safedecimal.decayingaftermath.medical.*;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(value=MedicalOrganOverlay.class,remap=false)
abstract class OrganMixin {
    @Unique private static final String EXTRACT="extract(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lio/github/safedecimal/decayingaftermath/medical/BodySnapshot;DDLio/github/safedecimal/decayingaftermath/medical/BodyPart;ZI)V";
    // Keep Abjection's cutaway, muscles and picking. Heart is the last glyph, drawn in front.
    @ModifyExpressionValue(method=EXTRACT,at=@At(value="FIELD",target="Lio/github/safedecimal/decayingaftermath/client/MedicalOrganOverlay;GLYPHS:Ljava/util/List;"))
    private static List<?> nsfwaddon$still(List<?> glyphs){
        return GoreClient.level==GoreLevel.REALISTIC?List.of():glyphs.subList(0,glyphs.size()-1);
    }
    @Inject(method=EXTRACT,at=@At("TAIL"))
    private static void nsfwaddon$organs(GuiGraphicsExtractor g,BodySnapshot body,double x,double y,
            BodyPart part,boolean slim,int flash,CallbackInfo ci){
        if(part!=null&&!body.part(part).amputated())TissueView.overlay(g,part,slim);
        Organs.draw(g,body,x,y,part,flash);
    }
}
