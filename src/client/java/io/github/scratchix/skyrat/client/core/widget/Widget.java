package io.github.scratchix.skyrat.client.core.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;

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
            GuiGraphicsExtractor extractor,
            int x,
            int y
    );

    default void renderPreview(
            GuiGraphicsExtractor extractor,
            int x,
            int y
    ) {
        render(extractor, x, y);
    }
}
