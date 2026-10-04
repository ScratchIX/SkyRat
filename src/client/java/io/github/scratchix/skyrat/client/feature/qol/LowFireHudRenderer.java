package io.github.scratchix.skyrat.client.feature.qol;

import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

public final class LowFireHudRenderer {

    private static final Identifier FIRE_0 =
            Identifier.ofVanilla("textures/block/fire_0.png");

    private static final Identifier FIRE_1 =
            Identifier.ofVanilla("textures/block/fire_1.png");

    private static final Identifier HUD_ID =
            Identifier.of("skyrat", "low_fire");

    private static final int FIRE_HEIGHT = 64;
    private static final int TILE_SIZE = 32;

    private LowFireHudRenderer() {
    }

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CROSSHAIR,
                HUD_ID,
                LowFireHudRenderer::render
        );
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (!isEnabled()) {
            return;
        }

        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();

        int top = height - FIRE_HEIGHT;

        for (int x = 0; x < width; x += TILE_SIZE) {
            Identifier texture = ((x / TILE_SIZE) & 1) == 0 ? FIRE_0 : FIRE_1;

            context.drawTexture(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    x,
                    top,
                    0.0F,
                    0.0F,
                    TILE_SIZE,
                    TILE_SIZE,
                    16,
                    16
            );

            context.drawTexture(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    x,
                    top + TILE_SIZE,
                    0.0F,
                    0.0F,
                    TILE_SIZE,
                    TILE_SIZE,
                    16,
                    16
            );
        }
    }

    private static boolean isEnabled() {
        return ModuleManager.getModule("Low Fire") != null
                && ModuleManager.getModule("Low Fire").isEnabled();
    }
}
