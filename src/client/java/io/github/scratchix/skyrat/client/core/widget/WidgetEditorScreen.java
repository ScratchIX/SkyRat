package io.github.scratchix.skyrat.client.core.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class WidgetEditorScreen extends Screen {

    private static final int BACKGROUND = 0xCC0D0D0F;
    private static final int PANEL = 0xFF16161B;
    private static final int BORDER = 0xFF292932;
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int TEXT = 0xFFF2F2F5;
    private static final int TEXT_MUTED = 0xFF8E8E98;

    private Widget draggingWidget;
    private int dragOffsetX;
    private int dragOffsetY;

    public WidgetEditorScreen() {
        super(Component.literal("SkyRat Widget Editor"));
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor extractor,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);

        extractor.fill(0, 0, width, height, BACKGROUND);

        extractor.fill(20, 20, width - 20, 62, PANEL);
        extractor.fill(20, 20, width - 20, 21, BORDER);

        extractor.text(
                font,
                Component.literal("SkyRat Widget Editor"),
                34,
                34,
                TEXT,
                true
        );

        extractor.text(
                font,
                Component.literal("Drag widgets to reposition them. Positions are saved automatically."),
                34,
                49,
                TEXT_MUTED,
                false
        );

        for (Widget widget : WidgetManager.getWidgets()) {
            if (!widget.isVisible()) {
                continue;
            }

            int x = WidgetManager.getX(widget);
            int y = WidgetManager.getY(widget);

            extractor.fill(
                    x,
                    y,
                    x + widget.getWidth(),
                    y + widget.getHeight(),
                    PANEL
            );

            extractor.fill(
                    x,
                    y,
                    x + widget.getWidth(),
                    y + 2,
                    PURPLE
            );

            extractor.text(
                    font,
                    Component.literal(widget.getId()),
                    x + 6,
                    y + 6,
                    TEXT,
                    false
            );
        }

        extractor.text(
                font,
                Component.literal("ESC to close"),
                34,
                height - 28,
                TEXT_MUTED,
                false
        );
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
    ) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        for (Widget widget : WidgetManager.getWidgets()) {
            int x = WidgetManager.getX(widget);
            int y = WidgetManager.getY(widget);

            if (mouseX >= x
                    && mouseX <= x + widget.getWidth()
                    && mouseY >= y
                    && mouseY <= y + widget.getHeight()) {
                draggingWidget = widget;
                dragOffsetX = (int) mouseX - x;
                dragOffsetY = (int) mouseY - y;
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event,
            double deltaX,
            double deltaY
    ) {
        if (draggingWidget != null
                && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            WidgetManager.setPosition(
                    draggingWidget,
                    (int) event.x() - dragOffsetX,
                    (int) event.y() - dragOffsetY
            );

            return true;
        }

        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(
            MouseButtonEvent event
    ) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            draggingWidget = null;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
