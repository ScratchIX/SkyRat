package io.github.scratchix.skyrat.client.core.widget;

import io.github.scratchix.skyrat.client.core.overlay.Overlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class WidgetOverlay implements Overlay {

    @Override
    public String getId() {
        return "skyrat.widgets";
    }

    @Override
    public void render(GuiGraphicsExtractor extractor) {
        WidgetManager.renderAll(extractor);
    }
}