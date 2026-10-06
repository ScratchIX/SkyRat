package io.github.scratchix.skyrat.client.core.overlay;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface Overlay {

    String getId();

    default boolean isVisible() {
        return true;
    }

    void render(GuiGraphicsExtractor extractor);
}