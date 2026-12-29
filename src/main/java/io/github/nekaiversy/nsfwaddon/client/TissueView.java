package io.github.nekaiversy.nsfwaddon.client;

import io.github.nekaiversy.nsfwaddon.gore.*;
import io.github.safedecimal.decayingaftermath.client.*;
import io.github.safedecimal.decayingaftermath.medical.*;
import io.github.safedecimal.decayingaftermath.ragdola.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import java.util.*;

public final class TissueView {
    private static final Map<Integer,GoreEvent> living=new HashMap<>();
    private static final Map<RagBody,Long> born=new WeakHashMap<>();
    static void age(Minecraft mc,GoreEvent e){
        if(mc.level==null)return;
        for(var body:RagWorld.bodies(mc.level))if(body.dead()&&body.id()==e.subject()){
            born.put(body,mc.level.getGameTime()-e.value());
            return;
        }
    }
    static void receive(GoreEvent e){
        if(e.value()==0&&e.extra()==0)living.remove(e.subject());
        else living.put(e.subject(),e);
    }
    static void clear(){living.clear();born.clear();}
    static void register(){
        LevelExtractionEvents.END_EXTRACTION.register(ctx->{
            var mc=Minecraft.getInstance();
            if(mc.level==null||!GoreClient.level.detailed())return;
            long now=mc.level.getGameTime();
            if(now%100==0)living.keySet().removeIf(id->mc.level.getEntity(id)==null);
            if(GoreClient.level!=GoreLevel.REALISTIC||RagWorld.bodies(mc.level).isEmpty())return;
            var corpses=new IdentityHashMap<RagBody.Appearance,RagBody>();
            for(var b:RagWorld.bodies(mc.level))if(b.dead())corpses.put(b.appearance(),b);
            for(var state:ctx.levelState().entityRenderStates){
                var draw=state.getData(RagClient.DRAW);
                if(draw==null)continue;
                var b=corpses.get(draw.look());
                if(b==null)continue;
                Long start=born.get(b);
                if(start==null)continue;
                long age=now-start;
                var pos=BlockPos.containing(b.bounds().getCenter());
                float temperature=mc.level.getBiome(pos).value().getBaseTemperature();
                float elapsed=age*Math.clamp(.55f+.7f*temperature,.15f,2f);
                int tint=elapsed>1100?0x706552:elapsed>520?0x97a382:elapsed>180?0xc2bbad:0xffffff;
                if(tint!=0xffffff)state.setData(RagClient.DRAW,new RagClient.Draw(draw.pose(),draw.look(),
                        draw.fade(),draw.hideHead(),tint));
            }
        });
    }
    private static GoreEvent patient(){
        var mc=Minecraft.getInstance();
        if(mc.player==null)return null;
        if(CoopPatientScreen.active()){
            var uuid=CoopPatientScreen.patientUuid();
            for(var p:mc.level.players())if(p.getUUID().equals(uuid))return living.get(p.getId());
            return null;
        }
        return living.get(mc.player.getId());
    }
    static boolean punctured(MedicalOrgan organ){
        var state=patient();
        return state!=null&&organ!=MedicalOrgan.BRAIN&&(state.extra()&(1<<OrganType.valueOf(organ.name()).ordinal()))!=0;
    }
    public static void overlay(GuiGraphicsExtractor g,BodyPart part,boolean slim){
        if(GoreClient.level!=GoreLevel.REALISTIC||part==null)return;
        var state=patient();
        if(state==null)return;
        int stage=(state.value()>>>(part.ordinal()*3))&7;
        if(stage==0)return;
        var b=MinecraftBodyLayout.box(part,slim);
        int color=switch(stage){case 1->0x6252557c;case 2->0x9047395e;case 3->0xb5241e31;default->0xc92c3023;};
        for(int y=3;y<b.height()-3;y+=2){
            int offset=(y*31)%3;
            g.fill(b.x()+2+offset,b.y()+y,b.x()+b.width()-4+offset,b.y()+y+2,color);
        }
    }
}
