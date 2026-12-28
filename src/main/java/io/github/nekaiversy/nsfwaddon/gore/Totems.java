package io.github.nekaiversy.nsfwaddon.gore;

import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import io.github.safedecimal.decayingaftermath.medical.*;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.Items;

public final class Totems {
    private Totems(){}
    // Vanilla and Abjection can check protection several times for one death, including on the next tick.
    private static final Map<ServerPlayer,BodyModel> FAILED=new WeakHashMap<>();
    public static void clear(ServerPlayer player){FAILED.remove(player);}
    public static Boolean handle(ServerPlayer p,DamageSource source){
        if(!ServerMedicalSystem.isReady(p))return null;
        BodyModel body=ServerMedicalSystem.get(p);
        if(body.mode()!=BodySnapshot.Mode.DEAD){clear(p);return null;}
        if(FAILED.get(p)==body)return false;
        var level=GoreRules.level(p);
        if(!level.detailed()||source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return null;
        for(var hand:InteractionHand.values()){
            var item=p.getItemInHand(hand);
            if(item.isEmpty()||item.get(DataComponents.DEATH_PROTECTION)==null) continue;
            if(!item.is(Items.TOTEM_OF_UNDYING))return null;
            var used=item.copyWithCount(1);
            item.shrink(1);
            p.getInventory().setChanged();
            p.containerMenu.broadcastChanges();
            if(level==GoreLevel.HARD){
                ((BodyAccess)(Object)body).nsfwaddon$rescue();
                p.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(used.getItem()));
                net.minecraft.advancements.triggers.CriteriaTriggers.USED_TOTEM.trigger(p,used);
                p.level().broadcastEntityEvent(p,(byte)35);
                ServerMedicalSystem.syncNow(p);
                return true;
            }
            FAILED.put(p,body);
            for(var watcher:p.level().players())if(watcher==p||watcher.distanceToSqr(p)<32*32)
                new GoreEvent(GoreEvent.BREAK,p.getId(),watcher==p?1:0,0,p.getX(),p.getEyeY(),p.getZ()).send(watcher);
            return false;
        }
        return null;
    }
}
