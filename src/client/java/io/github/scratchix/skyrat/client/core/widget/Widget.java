package io.github.scratchix.skyrat.client.core.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public interface Widget {

    String getId();

    int getDefaultX();

    int getDefaultY();

    int getWidth();

    int getHeight();

    default boolean isVisible() {
        return true;
    }

    void render(
            DrawContext context,
            RenderTickCounter tickCounter,
            int x,
            int y
    );
}
