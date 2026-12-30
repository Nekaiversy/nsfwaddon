package io.github.nekaiversy.nsfwaddon.client;

import io.github.nekaiversy.nsfwaddon.gore.*;
import io.github.safedecimal.decayingaftermath.client.Minigame3dRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.*;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.*;
import net.minecraft.world.item.*;
import java.util.*;

public final class TotemBreak {
    private TotemBreak(){}
    private static ItemStack icon;
    private static final List<Break> observers=new ArrayList<>();
    private record Break(GoreEvent event,long at){}
    private static int age=-1;
    private static long ticks;
    private static SimpleSoundInstance sound;
    private static final Model.Simple[] shards=new Model.Simple[3];
    static void start(Minecraft mc,GoreEvent e){
        if(e.value()==0){if(observers.size()<64)observers.add(new Break(e,ticks+20));return;}
        clearSound(mc);
        age=0;
        sound=SimpleSoundInstance.forUI(Holder.direct(SoundEvents.TOTEM_USE),1f,1f);
        mc.getSoundManager().play(sound);
    }
    private static void clearSound(Minecraft mc){
        if(sound!=null)mc.getSoundManager().stop(sound);
        sound=null;
    }
    static void reset(Minecraft mc){clearSound(mc);age=-1;observers.clear();}
    static void tick(Minecraft mc){
        if(mc.isPaused()||mc.level==null)return;
        ticks++;
        if(age>=0 && ++age==20){
            clearSound(mc);
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK,1f,1f));
        }
        if(age>=40)age=-1;
        observers.removeIf(p->{
            if(p.at>ticks)return false;
            var e=p.event;
            mc.level.playLocalSound(e.x(),e.y(),e.z(),SoundEvents.ITEM_BREAK.value(),SoundSource.PLAYERS,1,1,false);
            var r=mc.level.getRandom();
            for(int i=0;i<24;i++)mc.level.addParticle(new ItemParticleOption(ParticleTypes.ITEM,Items.TOTEM_OF_UNDYING),
                    e.x(),e.y(),e.z(),(r.nextFloat()-.5)*.3,r.nextFloat()*.16,(r.nextFloat()-.5)*.3);
            return true;
        });
    }
    static void draw(GuiGraphicsExtractor g) {
        if(age<0)return;
        float delta=Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        drawPhase(g,(age+delta)/40f);
    }
    public static boolean active(){return age>=0;}
    public static void drawOverDeathScreen(GuiGraphicsExtractor g){draw(g);}
    public static void drawPhase(GuiGraphicsExtractor g,float t){
        float x=g.guiWidth()/2f,y=g.guiHeight()/2f;
        float r=Math.min(108,g.guiHeight()*.35f);
        g.nextStratum();
        g.pose().pushMatrix();
        g.pose().identity();
        if(!Trauma.shattered(t)){
            float a=Math.min(1,t*2.8f);
            float zoom=r*(1-(1-a)*(1-a)*(1-a))/16f;
            float shake=t>=.45f?(float)Math.sin(t*290)*2:0;
            g.pose().translate(x+shake,y+(1-a)*r*.4f);
            g.pose().rotate((float)Math.sin(t*16)*.13f);
            g.pose().scale(Math.max(.01f,zoom),Math.max(.01f,zoom));
            if(icon==null)icon=new ItemStack(Items.TOTEM_OF_UNDYING);
            g.item(icon,-8,-8);
            if(t>=.45f){
                g.nextStratum();
                for(int i=-6;i<=5;i++){
                    int u=(i+7)%4/2-1;
                    g.fill(u,i,u+1,i+1,0xff422b19);
                    if(i>-2&&i<3)g.fill(i+1,i,i+2,i+1,0xff563521);
                }
            }
        }else{
            float f=2*t-1;
            for(int i=0;i<22;i++){
                double angle=i*2.39996;
                float dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);
                float size=r*(.13f+(i%4)*.027f)*(1-f*f);
                // Scatter from the head, wings and base of the icon, then accelerate downwards.
                float u=((i*7)%11-5)*.063f,v=((i*13)%23-11)*.036f;
                if(v<-.12f || v>.12f)u*=.52f;
                float dist=r*f*(.34f+((i*17)%23)*.084f);
                float px=x+u*r+dx*dist,py=y+v*r+dy*dist+r*(2.6f*f*f-(.1f+i%4*.18f)*f);
                int type=i%5==0?2:i%2;
                if(shards[type]==null)shards[type]=Minigame3dRenderer.buildSingleBoxModel(
                        type*12,0,type*12,0,4,5,2,20.28f,0);
                if(size>1)Minigame3dRenderer.renderSkinBox(g,shards[type],
                        Identifier.fromNamespaceAndPath("nsfwaddon","textures/effect/fragments.png"),
                        px-size,py-size,px+size,py+size,size*3,dx*360*f,dy*540*f,-1f/3);
            }
        }
        g.pose().popMatrix();
    }
}
