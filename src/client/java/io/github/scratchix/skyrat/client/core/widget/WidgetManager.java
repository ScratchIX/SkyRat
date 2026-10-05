package io.github.scratchix.skyrat.client.core.widget;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WidgetManager {

    private static final List<Widget> WIDGETS = new ArrayList<>();
    private static boolean initialized = false;

    private WidgetManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        initialized = true;
    }

    public static void register(Widget widget) {
        if (widget == null) {
            throw new IllegalArgumentException("Widget cannot be null.");
        }

        if (getWidget(widget.getId()) != null) {
            throw new IllegalArgumentException(
                    "A widget named '" + widget.getId() + "' is already registered."
            );
        }

        WIDGETS.add(widget);
    }

    public static void unregister(String id) {
        WIDGETS.removeIf(widget -> widget.getId().equals(id));
    }

    public static Widget getWidget(String id) {
        for (Widget widget : WIDGETS) {
            if (widget.getId().equals(id)) {
                return widget;
            }
        }

        return null;
    }

    public static List<Widget> getWidgets() {
        return Collections.unmodifiableList(WIDGETS);
    }

    public static int getX(Widget widget) {
        ConfigManager.WidgetPosition position =
                ConfigManager.getWidgetPositions().get(widget.getId());

        return position == null ? widget.getDefaultX() : position.x();
    }

    public static int getY(Widget widget) {
        ConfigManager.WidgetPosition position =
                ConfigManager.getWidgetPositions().get(widget.getId());

        return position == null ? widget.getDefaultY() : position.y();
    }

    public static void setPosition(Widget widget, int x, int y) {
        if (widget == null) {
            return;
        }

        ConfigManager.setWidgetPosition(widget.getId(), x, y);
    }

    public static void renderAll(
            DrawContext context,
            RenderTickCounter tickCounter
    ) {
        for (Widget widget : WIDGETS) {
            if (!widget.isVisible()) {
                continue;
            }

            try {
                widget.render(
                        context,
                        tickCounter,
                        getX(widget),
                        getY(widget)
                );
            } catch (Throwable throwable) {
                System.err.println(
                        "[SkyRat] Widget '" + widget.getId() +
                        "' failed to render: " + throwable.getMessage()
                );
            }
        }
    }
}
