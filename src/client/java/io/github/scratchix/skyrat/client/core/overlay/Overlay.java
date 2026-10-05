package io.github.scratchix.skyrat.client.core.overlay;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public interface Overlay {

    String getId();

    default boolean isVisible() {
        return true;
    }

    void render(
            DrawContext context,
            RenderTickCounter tickCounter
    );
}
