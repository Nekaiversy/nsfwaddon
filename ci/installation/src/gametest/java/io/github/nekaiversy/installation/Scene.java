package io.github.nekaiversy.installation;

import io.github.safedecimal.decayingaftermath.client.*;
import io.github.safedecimal.decayingaftermath.medical.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class Scene extends Screen {
    final float phase;
    Scene(float phase){super(Component.empty());this.phase=phase;}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        g.fill(0,0,width,height,0xe01c242a);
        if(phase<0){
            float scale=height/90f;
            g.pose().pushMatrix();
            g.pose().translate(width/2f-110*scale,height/2f-61*scale);
            g.pose().scale(scale,scale);
            var body=ClientMedicalState.snapshot();
            if(phase==-5)body=body.withCardiacTicks(-100);
            for(var part:new BodyPart[]{BodyPart.HEAD,BodyPart.TORSO})
                MedicalOrganOverlay.extract(g,body,phase==-1?97:123,68,part,false);
            g.pose().popMatrix();
        }else try {
            Class.forName("io.github.nekaiversy.nsfwaddon.client.TotemBreak")
                    .getMethod("drawPhase",GuiGraphicsExtractor.class,float.class).invoke(null,g,phase);
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
}
