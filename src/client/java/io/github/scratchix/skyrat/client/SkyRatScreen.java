package io.github.scratchix.skyrat.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SkyRatScreen extends Screen {
    private static final int PANEL_WIDTH = 760;
    private static final int PANEL_HEIGHT = 460;
    private static final int SIDEBAR_WIDTH = 180;
    private static final int CORNER_RADIUS = 7;

    private int panelX;
    private int panelY;

    public SkyRatScreen() {
        super(Text.literal("SkyRat"));
    }

    @Override
    protected void init() {
        panelX = Math.max(20, (this.width - PANEL_WIDTH) / 2);
        panelY = Math.max(20, (this.height - PANEL_HEIGHT) / 2);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Darken the world behind the popup.
        context.fill(0, 0, this.width, this.height, 0xA8000000);

        int panelRight = panelX + PANEL_WIDTH;
        int panelBottom = panelY + PANEL_HEIGHT;

        // Main panel and subtle border.
        drawRoundedRect(context, panelX - 1, panelY - 1, panelRight + 1, panelBottom + 1, 0xFF111111, CORNER_RADIUS + 1);
        drawRoundedRect(context, panelX, panelY, panelRight, panelBottom, 0xFF191919, CORNER_RADIUS);

        // Sidebar.
        context.fill(panelX + 1, panelY + 1, panelX + SIDEBAR_WIDTH, panelBottom - 1, 0xFF141414);

        // Header.
        context.fill(panelX + SIDEBAR_WIDTH, panelY + 1, panelRight - 1, panelY + 72, 0xFF1D1D1D);
        context.fill(panelX + SIDEBAR_WIDTH, panelY + 71, panelRight - 1, panelY + 72, 0xFF252525);

        // SkyRat title.
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("SkyRat"),
                panelX + 24,
                panelY + 24,
                0xFFFFFFFF
        );

        context.drawText(
                this.textRenderer,
                Text.literal("CLIENT CONFIGURATION"),
                panelX + SIDEBAR_WIDTH + 24,
                panelY + 20,
                0xFF777777,
                false
        );

        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Modules"),
                panelX + SIDEBAR_WIDTH + 24,
                panelY + 39,
                0xFFE5E5E5
        );

        // Close button.
        int closeX = panelRight - 38;
        int closeY = panelY + 19;
        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("×"),
                closeX,
                closeY,
                0xFFAAAAAA
        );

        // Sidebar navigation placeholders.
        drawSidebarItem(context, "Overview", panelX + 14, panelY + 92, true);
        drawSidebarItem(context, "Modules", panelX + 14, panelY + 132, false);
        drawSidebarItem(context, "Settings", panelX + 14, panelY + 172, false);

        // Placeholder content.
        int contentX = panelX + SIDEBAR_WIDTH + 24;
        int contentY = panelY + 102;

        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Module configuration"),
                contentX,
                contentY,
                0xFFFFFFFF
        );

        context.drawText(
                this.textRenderer,
                Text.literal("Your SkyRat modules and settings will appear here."),
                contentX,
                contentY + 24,
                0xFF888888,
                false
        );

        // Empty feature cards to establish the future layout.
        drawPlaceholderCard(context, contentX, contentY + 62, 250, 82, "Modules");
        drawPlaceholderCard(context, contentX + 266, contentY + 62, 250, 82, "Settings");
        drawPlaceholderCard(context, contentX, contentY + 158, 516, 82, "Feature configuration");
    }

    private void drawSidebarItem(DrawContext context, String label, int x, int y, boolean selected) {
        if (selected) {
            drawRoundedRect(context, x, y - 5, x + SIDEBAR_WIDTH - 28, y + 25, 0xFF262626, 5);
        }

        context.drawText(
                this.textRenderer,
                Text.literal(label),
                x + 12,
                y + 5,
                selected ? 0xFFFFFFFF : 0xFF8A8A8A,
                false
        );
    }

    private void drawPlaceholderCard(DrawContext context, int x, int y, int width, int height, String label) {
        drawRoundedRect(context, x, y, x + width, y + height, 0xFF202020, 5);
        context.drawText(
                this.textRenderer,
                Text.literal(label),
                x + 14,
                y + 14,
                0xFFBDBDBD,
                false
        );
        context.drawText(
                this.textRenderer,
                Text.literal("Coming soon"),
                x + 14,
                y + 36,
                0xFF666666,
                false
        );
    }

    private void drawRoundedRect(DrawContext context, int left, int top, int right, int bottom, int color, int radius) {
        int r = Math.min(radius, Math.min((right - left) / 2, (bottom - top) / 2));

        context.fill(left + r, top, right - r, bottom, color);
        context.fill(left, top + r, right, bottom - r, color);

        context.fill(left, top + 2, left + r, top + r, color);
        context.fill(right - r, top + 2, right, top + r, color);
        context.fill(left, bottom - r, left + r, bottom - 2, color);
        context.fill(right - r, bottom - r, right, bottom - 2, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int closeX = panelX + PANEL_WIDTH - 48;
        int closeY = panelY + 8;

        if (button == 0
                && mouseX >= closeX
                && mouseX <= closeX + 32
                && mouseY >= closeY
                && mouseY <= closeY + 36) {
            this.close();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
