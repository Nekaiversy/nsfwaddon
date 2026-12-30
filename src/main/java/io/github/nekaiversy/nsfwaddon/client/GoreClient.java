package io.github.nekaiversy.nsfwaddon.client;

import io.github.nekaiversy.nsfwaddon.gore.*;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.minecraft.client.Minecraft;

public final class GoreClient {
    public static GoreLevel level=GoreLevel.MEDIUM;
    static boolean admin;
    public static void register(){
        FallView.register();TissueView.register();
        ClientPlayNetworking.registerGlobalReceiver(GoreEvent.TYPE,(event,ctx)->ctx.client().execute(()->receive(ctx.client(),event)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler,mc)->{level=GoreLevel.MEDIUM;admin=false;TotemBreak.reset(mc);FallView.reset();TissueView.clear();});
    }
    private static void receive(Minecraft mc,GoreEvent e){
        if(e.kind()==GoreEvent.AGE)TissueView.age(mc,e);
        else if(e.kind()==GoreEvent.TISSUE)TissueView.receive(e);
        else if(e.kind()==GoreEvent.FALL)FallView.receive(mc,e);
        else if(e.kind()==GoreEvent.BREAK)TotemBreak.start(mc,e); else if(e.kind()==GoreEvent.SYNC||e.kind()==GoreEvent.OPEN){
            if(e.value()<GoreLevel.HARD.ordinal()){FallView.reset();TissueView.clear();}
            level=GoreLevel.values()[Math.clamp(e.value(),0,GoreLevel.values().length-1)];
            admin=e.extra()==1;
            if(mc.gui.screen() instanceof GoreScreen screen)screen.sync();
            else if(e.kind()==GoreEvent.OPEN)mc.gui.setScreen(new GoreScreen(mc.gui.screen()));
        }
    }
}
