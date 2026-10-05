package io.github.scratchix.skyrat.client.core.widget;

import io.github.scratchix.skyrat.client.core.overlay.Overlay;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class WidgetOverlay implements Overlay {

    @Override
    public String getId() {
        return "skyrat.widgets";
    }

    @Override
    public void render(
            DrawContext context,
            RenderTickCounter tickCounter
    ) {
        WidgetManager.renderAll(context, tickCounter);
    }
}
