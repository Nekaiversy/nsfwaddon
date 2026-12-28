package io.github.nekaiversy.nsfwaddon.client;

import com.google.gson.*;
import io.github.nekaiversy.nsfwaddon.gore.GoreLevel;
import io.github.safedecimal.decayingaftermath.client.*;
import io.github.safedecimal.decayingaftermath.medical.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static io.github.safedecimal.decayingaftermath.client.MedicalOrgan.*;

public final class Organs {
    private Organs(){}
    private record Slot(MedicalOrgan organ,float x,float y,int span){}
    private static final Slot[] slots={
        new Slot(BRAIN,110,34,26),new Slot(RIGHT_LUNG,102,63,20),new Slot(LEFT_LUNG,117,63,20),
        new Slot(RIGHT_KIDNEY,99,84,10),new Slot(LEFT_KIDNEY,122,84,10),new Slot(LIVER,105,77,20),
        new Slot(STOMACH,118,78,12),new Slot(PANCREAS,111,83,16),new Slot(INTESTINES,110,92,26),
        new Slot(HEART,112,65,14)
    };
    private record Mesh(Model.Simple geometry,Identifier texture){}
    private static final Map<MedicalOrgan,Mesh> meshes=new EnumMap<>(MedicalOrgan.class);

    // Read the editable box-UV source directly. Blockbench Y points up, ModelPart Y points down.
    private static Mesh bake(Slot slot){
        String id=slot.organ.id();
        var mesh=new MeshDefinition();
        var boxes=CubeListBuilder.create();
        try(var in=new InputStreamReader(Objects.requireNonNull(Organs.class.getResourceAsStream(
                "/assets/nsfwaddon/organs/"+id+".bbmodel")),StandardCharsets.UTF_8)){
            for(var element:JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("elements")){
                var cube=element.getAsJsonObject();
                var uv=cube.getAsJsonArray("uv_offset");
                var a=cube.getAsJsonArray("from");
                var b=cube.getAsJsonArray("to");
                float x=a.get(0).getAsFloat(),y=b.get(1).getAsFloat(),z=a.get(2).getAsFloat();
                boxes.texOffs(uv.get(0).getAsInt(),uv.get(1).getAsInt()).addBox(x,-y,z,
                        b.get(0).getAsFloat()-x,y-a.get(1).getAsFloat(),b.get(2).getAsFloat()-z);
            }
        }catch(IOException e){throw new UncheckedIOException(e);}
        // GuiSkinRenderer anchors a 1.601-block player at the bottom of the viewport.
        mesh.getRoot().addOrReplaceChild(id,boxes,PartPose.offset(0,1.601f*16-slot.span*.5f,0));
        return new Mesh(new Model.Simple(LayerDefinition.create(mesh,64,64).bakeRoot(),RenderTypes::entityTranslucent),
                Identifier.fromNamespaceAndPath("nsfwaddon","textures/organs/"+id+".png"));
    }
    public static float pulse(BodySnapshot b){
        if(b.bpm()<=0||b.cardiacArrest()||b.mode()==BodySnapshot.Mode.DEAD)return 0;
        double t=CoopPatientScreen.active()&&CoopPatientScreen.snapshot()==b?
                MedicalClient.patientBeatPhase():MedicalClient.beatPhase();
        double d=(t-.32)/.115;
        return (float)Math.exp(-d*d);
    }
    public static void draw(GuiGraphicsExtractor g,BodySnapshot b,double x,double y,BodyPart inspected,int flash){
        if(inspected==null||b.part(inspected).amputated())return;
        boolean volume=GoreClient.level==GoreLevel.REALISTIC;
        var hover=MedicalOrganOverlay.hover(b,x,y,inspected);
        var punctures=b.survival().organs().punctures();
        float beat=pulse(b);
        for(var slot:slots){
            var organ=slot.organ;
            if(organ.part()!=inspected)continue;
            float health=organ.condition(b);
            if(volume){
                Mesh mesh=meshes.computeIfAbsent(organ,k->bake(slot));
                float scale=organ==HEART?1.03f-.18f*beat:.96f;
                float radius=slot.span*scale*.5f;
                float yaw=Double.isFinite(x)?Math.clamp((float)(x-110)*1.35f,-23,23):12;
                float pitch=Double.isFinite(y)?Math.clamp((float)(y-slot.y)*.4f,-12,10):-8;
                if(hover==organ){
                    radius*=1.1f;scale*=1.1f;
                    g.fill((int)slot.x-3,(int)slot.y-3,(int)slot.x+3,(int)slot.y+3,0xffffd998);
                }
                Minigame3dRenderer.renderSkinBox(g,mesh.geometry,mesh.texture,slot.x-radius,slot.y-radius,
                        slot.x+radius,slot.y+radius,16*scale,pitch,yaw,-slot.span/32f);
            }else if(organ==HEART){
                g.pose().pushMatrix();
                g.pose().translate(slot.x,slot.y);
                float scale=1.05f-.21f*beat;
                g.pose().scale(scale,scale);
                int edge=hover==HEART?0xffffd998:health<.4f?flash:0xff691a36;
                g.fill(-2,-5,1,-2,0xff7c9bb4);
                g.fill(-4,-3,4,3,edge);g.fill(-2,3,3,5,edge);
                g.fill(-3,-2,3,2,health<.6f?0xff95334b:0xffd85262);
                g.fill(-1,2,2,4,0xffae2a42);g.fill(-2,-2,0,-1,0xffff9494);
                g.fill(0,-3,1,1,0xff8f526e);g.fill(1,1,2,3,0xff89314c);
                g.pose().popMatrix();
            }
            if(!GoreClient.level.detailed())continue;
            boolean hole=TissueView.punctured(organ)||(organ==LEFT_LUNG&&punctures.left()>0)||(organ==RIGHT_LUNG&&punctures.right()>0);
            if(hole||health<.93f){
                int cx=(int)slot.x,cy=(int)slot.y;
                g.fill(cx-2,cy,cx+1,cy+1,0xff9b202c);
                g.fill(cx,cy-1,cx+2,cy,health<.25f?flash:0xffed7254);
                if(hole)g.fill(cx-1,cy-1,cx+1,cy+1,0xff2a0b19);
            }
        }
    }
}
