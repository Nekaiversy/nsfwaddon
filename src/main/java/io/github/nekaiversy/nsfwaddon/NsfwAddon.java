package io.github.nekaiversy.nsfwaddon;

import io.github.nekaiversy.nsfwaddon.network.SelfHarmNetwork;
import io.github.nekaiversy.nsfwaddon.server.AddonCommands;
import io.github.nekaiversy.nsfwaddon.server.ServerSuicideSystem;
import io.github.safedecimal.decayingaftermath.server.ServerMedicalSystem;
import net.fabricmc.api.ModInitializer;

public final class NsfwAddon implements ModInitializer {
    public static final String MOD_ID = "nsfwaddon";

    @Override
    public void onInitialize() {
        SelfHarmNetwork.register();
        ServerSuicideSystem.register();
        ServerMedicalSystem.registerActivity(SelfHarmNetwork::isActive, player -> {
            SelfHarmNetwork.reset(player);
            ServerSuicideSystem.cancel(player);
        });
        AddonCommands.register();
        io.github.nekaiversy.nsfwaddon.gore.GoreRules.register();
    }
}
