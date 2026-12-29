package io.github.nekaiversy.nsfwaddon.client;

import io.github.nekaiversy.nsfwaddon.gore.*;
import io.github.safedecimal.decayingaftermath.anatomy.*;
import io.github.safedecimal.decayingaftermath.ragdola.*;
import io.github.safedecimal.decayingaftermath.client.AftermathClient;
import io.github.safedecimal.decayingaftermath.compat.MedicalVisualPayload;
import io.github.safedecimal.decayingaftermath.compat.ClientMedicalVisuals;
import io.github.safedecimal.decayingaftermath.server.ServerBackpackSystem;
import io.github.safedecimal.decayingaftermath.server.ServerBriefcases;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public final class FallView {
    private record Sample(GoreEvent packet,float previous,long tick){
        float turn(float partial){return previous+((float)packet.x()-previous)*partial;}
    }
    private static final Map<Integer,Sample> samples=new HashMap<>();
    static void receive(Minecraft mc,GoreEvent e){
        if(mc.level==null||e.value()==0){samples.remove(e.subject());return;}
        var prev=samples.get(e.subject());
        samples.put(e.subject(),new Sample(e,prev==null?0:(float)prev.packet.x(),mc.level.getGameTime()));
    }
    static void reset(){samples.clear();}
    public static boolean turning(LivingEntity entity){
        return GoreClient.level.detailed() && samples.containsKey(entity.getId())
                && RagWorld.live(entity)==null;
    }
    public static List<Segment> pose(LivingEntity entity,List<Segment> rest,float partial){
        var s=samples.get(entity.getId());
        return s==null || !GoreClient.level.detailed()?rest:
                Tumble.pose(rest,s.turn(partial),(float)s.packet.y(),(float)s.packet.z());
    }
    static void register(){
        LevelExtractionEvents.END_EXTRACTION.register(ctx->{
            var mc=Minecraft.getInstance();
            if(mc.level==null||!GoreClient.level.detailed()){reset();return;}
            if(samples.isEmpty())return;
            long now=mc.level.getGameTime();
            samples.values().removeIf(s->now<s.tick||now-s.tick>(s.packet.extra()==1?300:12));
            float partial=ctx.deltaTracker().getGameTimeDeltaPartialTick(false);
            var mobs=new HashMap<UUID,Mob>();
            for(int id:samples.keySet())if(mc.level.getEntity(id) instanceof Mob mob && mob.isAlive())
                mobs.put(mob.getUUID(),mob);
            for(var state:ctx.levelState().entityRenderStates){
                if(!mobs.isEmpty() && state.getData(RagClient.DRAW)==null){
                    var mob=mobs.get(state.getData(RagClient.IDENTITY));
                    if(mob!=null){
                        state.setData(RagClient.INJURED,pose(mob,Anatomy.rest(mob,partial),partial));
                        continue;
                    }
                }
                if(!(state instanceof AvatarRenderState avatar)||state.getData(RagClient.DRAW)!=null)continue;
                var s=samples.get(avatar.id);
                if(s==null||!(mc.level.getEntity(avatar.id) instanceof Player player)||RagWorld.live(player)!=null)continue;
                var pose=Tumble.pose(Anatomy.rest(player,partial),s.turn(partial),(float)s.packet.y(),(float)s.packet.z());
                var worn=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);
                for(var slot:EquipmentSlot.values()){
                    if(slot==EquipmentSlot.MAINHAND||slot==EquipmentSlot.OFFHAND)continue;
                    var stack=player.getItemBySlot(slot);
                    if(!stack.isEmpty())worn.put(slot,stack.copyWithCount(1));
                }
                var visual=ClientMedicalVisuals.forLiving(player);
                int mounts=ServerBriefcases.worn(player)&7;
                if(ServerBackpackSystem.hasBackpack(player))mounts|=8;
                for(var layer:net.minecraft.world.entity.player.PlayerModelPart.values())
                    if(player.isModelPartShown(layer))mounts|=16<<layer.ordinal();
                var look=new RagBody.Appearance(player.getUUID(),player.getId(),BuiltInRegistries.ENTITY_TYPE.getKey(player.getType()),
                        false,true,mounts,visual==null?MedicalVisualPayload.ZERO_FLAGS:visual.partFlags(),worn,List.of());
                state.setData(RagClient.DRAW,new RagClient.Draw(pose,look,1,false));
            }
        });
    }
    public static net.minecraft.world.phys.Vec2 control(net.minecraft.world.phys.Vec2 input){
        var player=Minecraft.getInstance().player;
        if(player==null||!GoreClient.level.detailed()||player.onGround()||player.isFallFlying())return input;
        var sample=samples.get(player.getId());
        if(sample==null)return input;
        return sample.packet.extra()==1?net.minecraft.world.phys.Vec2.ZERO:input.scale(1-.14f*sample.packet.value());
    }
    public static boolean camera(Quaternionf rotation,float partial){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.getCameraEntity()!=mc.player||!mc.options.getCameraType().isFirstPerson()
                ||AftermathClient.directing()||!GoreClient.level.detailed())return false;
        var s=samples.get(mc.player.getId());
        if(s==null)return false;
        var body=RagWorld.live(mc.player);
        if(s.packet.extra()==1&&body!=null){
            for(var seg:body.renderPose(mc.level.getGameTime(),partial)){
                if(seg.name().equals("head")){rotation.set(seg.rotation()).rotateY((float)Math.PI);return true;}
            }
        }
        float angle=s.turn(partial);
        if(GoreClient.level==GoreLevel.HARD){
            rotation.rotateZ(.349f*(float)Math.sin(angle)).rotateX(.12f*(float)Math.sin(angle*1.4));
        }else rotation.premul(new Quaternionf().rotationAxis(angle,(float)Math.cos(s.packet.y()),0,(float)Math.sin(s.packet.y())));
        return true;
    }
}
