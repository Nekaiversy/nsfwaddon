package io.github.nekaiversy.nsfwaddon.client;

import io.github.nekaiversy.nsfwaddon.gore.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.tabs.*;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class GoreScreen extends Screen {
    private final Screen parent;
    private CycleButton<GoreLevel> selector;
    public GoreScreen(Screen parent){super(Component.literal("NSFW|Addon"));this.parent=parent;}
    @Override protected void init(){
        var manager=new TabManager(this::addRenderableWidget,this::removeWidget);
        int w=Math.min(240,width-32);
        selector=CycleButton.<GoreLevel>builder(GoreRules::label,GoreClient.level)
                .withValues(GoreLevel.values())
                .withTooltip(v->Tooltip.create(Component.translatable("nsfwaddon.gore."+v.id()+".hint")))
                .create(0,0,w,20,Component.translatable("nsfwaddon.gore.label"),(button,value)->{
                    if(GoreClient.admin && minecraft.getConnection()!=null)
                        minecraft.getConnection().sendCommand("nsfw setGoreLvL "+value.id());
                });
        sync();
        var tab=new GridLayoutTab() {{layout.addChild(selector,0,0);}};
        var tabs=addRenderableWidget(MenuTabBar.builder(manager,width)
                .addTab(Component.translatable("nsfwaddon.gameplay"),tab).build());
        tabs.arrangeElements(width);
        manager.setTabArea(new ScreenRectangle(0,44,width,Math.max(22,height-88)));
        tabs.selectTab(0,false);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose())
                .bounds((width-w)/2,height-32,w,20).build());
    }
    @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g){
        super.extractRenderState(g);
        g.centeredText(font,title,width/2,27,0xffffffff);
    }
    void sync(){if(selector!=null){selector.setValue(GoreClient.level);selector.active=GoreClient.admin;}}
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
