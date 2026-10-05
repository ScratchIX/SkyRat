package io.github.scratchix.skyrat.client.core.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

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
        super(Text.literal("SkyRat Widget Editor"));
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        context.fill(0, 0, width, height, BACKGROUND);

        context.fill(20, 20, width - 20, 62, PANEL);
        context.fill(20, 20, width - 20, 21, BORDER);

        context.drawText(
                textRenderer,
                "SkyRat Widget Editor",
                34,
                34,
                TEXT,
                true
        );

        context.drawText(
                textRenderer,
                "Drag widgets to reposition them. Positions are saved automatically.",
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

            context.fill(
                    x,
                    y,
                    x + widget.getWidth(),
                    y + widget.getHeight(),
                    PANEL
            );

            context.fill(
                    x,
                    y,
                    x + widget.getWidth(),
                    y + 2,
                    PURPLE
            );

            context.drawText(
                    textRenderer,
                    widget.getId(),
                    x + 6,
                    y + 6,
                    TEXT,
                    false
            );
        }

        context.drawText(
                textRenderer,
                "ESC to close",
                34,
                height - 28,
                TEXT_MUTED,
                false
        );
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_1) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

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

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(
            double mouseX,
            double mouseY,
            int button,
            double deltaX,
            double deltaY
    ) {
        if (draggingWidget != null
                && button == GLFW.GLFW_MOUSE_BUTTON_1) {
            WidgetManager.setPosition(
                    draggingWidget,
                    (int) mouseX - dragOffsetX,
                    (int) mouseY - dragOffsetY
            );

            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
            draggingWidget = null;
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
