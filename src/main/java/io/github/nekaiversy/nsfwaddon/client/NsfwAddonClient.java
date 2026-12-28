package io.github.nekaiversy.nsfwaddon.client;

import io.github.safedecimal.decayingaftermath.client.ConsciousnessLayout;
import io.github.safedecimal.decayingaftermath.client.MedicalClient;
import io.github.safedecimal.decayingaftermath.client.MedicalOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class NsfwAddonClient implements ClientModInitializer, MedicalOverlay {
    @Override
    public void onInitializeClient() {
        GoreClient.register();
        SelfHarmScreen.register();
        SuicideClient.register();
        MedicalClient.registerOverlay(this);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SelfHarmScreen.ensureOpen(client);
            SuicideClient.tick(client); TotemBreak.tick(client);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SuicideClient.disconnect());
    }

    @Override public void update(Minecraft client, boolean intro) {
        CrisisScreen.sync(client, intro);
    }

    @Override public void reset() {
        SelfHarmScreen.reset();
        SuicideClient.reset();
        CrisisScreen.reset();
    }

    @Override public boolean blocksInventory() { return SelfHarmScreen.active(); }
    @Override public boolean hasForegroundMessage() { return SuicideClient.active(); }

    @Override public ConsciousnessLayout layout(GuiGraphicsExtractor g, ConsciousnessLayout current) {
        return Minecraft.getInstance().gui.screen() instanceof CrisisScreen screen
                ? screen.ring(current, g.guiWidth(), g.guiHeight()) : current;
    }

    @Override public void extract(GuiGraphicsExtractor g) {
        SuicideClient.extractOverlay(g); TotemBreak.draw(g);
        if (Minecraft.getInstance().gui.screen() instanceof CrisisScreen screen) screen.extractButton(g);
    }
}
