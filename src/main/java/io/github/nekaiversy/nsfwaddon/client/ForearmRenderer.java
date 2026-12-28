package io.github.nekaiversy.nsfwaddon.client;

import io.github.safedecimal.decayingaftermath.client.Minigame3dRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.Model;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;

final class ForearmRenderer {
    private static Model.Simple forearmClassic, forearmSlim;

    private ForearmRenderer() {}

    static void draw(GuiGraphicsExtractor g, float tension, double stabProgress) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean slim = player.getSkin().model() == PlayerModelType.SLIM;
        Identifier skin = player.getSkin().body().texturePath();
        Model.Simple model = getForearmModel(slim);

        float rx = -22f - tension * 6f + (float) (stabProgress * 8.0);
        float ry = 14f + (float) (stabProgress * 6.0);
        Minigame3dRenderer.renderSkinBox(g, model, skin, 26f, 120f, 230f, 254f, 180f, rx, ry, -0.52f);
    }

    private static Model.Simple getForearmModel(boolean slim) {
        float zRot = (float) (-Math.PI * 0.5);
        if (slim) {
            if (forearmSlim == null) forearmSlim = Minigame3dRenderer.buildSingleBoxModel(32, 48, 48, 48, 3, 12, 4, 18f, zRot);
            return forearmSlim;
        }
        if (forearmClassic == null) forearmClassic = Minigame3dRenderer.buildSingleBoxModel(32, 48, 48, 48, 4, 12, 4, 18f, zRot);
        return forearmClassic;
    }
}
