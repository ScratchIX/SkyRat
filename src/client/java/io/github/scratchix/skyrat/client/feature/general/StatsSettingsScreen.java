package io.github.scratchix.skyrat.client.feature.general;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class StatsSettingsScreen extends Screen {

    private static final int BACKGROUND = 0xFF0D0D0F;
    private static final int PANEL = 0xFF16161B;
    private static final int PANEL_HOVER = 0xFF1B1B22;
    private static final int BORDER = 0xFF292932;
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int TEXT = 0xFFF2F2F5;
    private static final int TEXT_SECONDARY = 0xFF8E8E98;
    private static final int TEXT_MUTED = 0xFF5F5F68;
    private static final int GREEN = 0xFF63D48A;
    private static final int RED = 0xFFE06B75;

    private static final int PANEL_WIDTH = 520;
    private static final int HEADER_HEIGHT = 58;
    private static final int ROW_HEIGHT = 30;
    private static final int CATEGORY_HEIGHT = 28;
    private static final int BOTTOM_HEIGHT = 52;

    private final Screen parent;

    private final List<StatsStat> visibleStats = new ArrayList<>();
    private final List<Button> statButtons = new ArrayList<>();

    private Button doneButton;

    private double scrollOffset = 0.0;

    public StatsSettingsScreen(Screen parent) {
        super(Component.literal("SkyRat Stats"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        rebuildStatList();
        rebuildButtons();
    }

    private void rebuildStatList() {
        visibleStats.clear();

        for (StatsStat stat : StatsStat.values()) {
            visibleStats.add(stat);
        }
    }

    private void rebuildButtons() {
        for (Button button : statButtons) {
            removeWidget(button);
        }

        statButtons.clear();

        if (doneButton != null) {
            removeWidget(doneButton);
            doneButton = null;
        }

        int panelX = (width - PANEL_WIDTH) / 2;
        int listTop = 35 + HEADER_HEIGHT;

        int contentY = listTop;
        String lastCategory = null;

        for (StatsStat stat : visibleStats) {

            if (!stat.getCategory().equals(lastCategory)) {
                lastCategory = stat.getCategory();
                contentY += CATEGORY_HEIGHT;
            }

            Button button = Button.builder(
                    Component.empty(),
                    clicked -> StatsManager.toggle(stat)
            ).bounds(
                    panelX + 18,
                    contentY,
                    PANEL_WIDTH - 36,
                    ROW_HEIGHT
            ).build();

            button.setAlpha(0.0F);

            statButtons.add(button);
            addRenderableWidget(button);

            contentY += ROW_HEIGHT;
        }

        int doneX = panelX + PANEL_WIDTH + 17;
        int doneY = height - 48;

        doneButton = Button.builder(
                Component.literal("Done"),
                clicked -> returnToParent()
        ).bounds(
                doneX,
                doneY,
                90,
                28
        ).build();

        doneButton.setAlpha(0.0F);

        addRenderableWidget(doneButton);
    }

    private void returnToParent() {
        if (minecraft != null) {
            minecraft.gui.setScreen(parent);
        }
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        int panelX = (width - PANEL_WIDTH) / 2;
        int listTop = 35 + HEADER_HEIGHT;
        int listBottom = height - BOTTOM_HEIGHT;

        if (mouseX >= panelX
                && mouseX <= panelX + PANEL_WIDTH
                && mouseY >= listTop
                && mouseY <= listBottom) {

            scrollOffset -= verticalAmount * 25.0;

            double maxScroll = getMaxScroll();

            if (scrollOffset < 0) {
                scrollOffset = 0;
            }

            if (scrollOffset > maxScroll) {
                scrollOffset = maxScroll;
            }

            updateButtonPositions();

            return true;
        }

        return super.mouseScrolled(
                mouseX,
                mouseY,
                horizontalAmount,
                verticalAmount
        );
    }

    private double getMaxScroll() {
        int contentHeight = 0;
        String lastCategory = null;

        for (StatsStat stat : visibleStats) {
            if (!stat.getCategory().equals(lastCategory)) {
                lastCategory = stat.getCategory();
                contentHeight += CATEGORY_HEIGHT;
            }

            contentHeight += ROW_HEIGHT;
        }

        int listHeight =
                height - BOTTOM_HEIGHT - (35 + HEADER_HEIGHT);

        return Math.max(
                0,
                contentHeight - listHeight
        );
    }

    private void updateButtonPositions() {
        int panelX = (width - PANEL_WIDTH) / 2;
        int listTop = 35 + HEADER_HEIGHT;

        int contentY = listTop;
        String lastCategory = null;

        for (int i = 0; i < visibleStats.size(); i++) {
            StatsStat stat = visibleStats.get(i);

            if (!stat.getCategory().equals(lastCategory)) {
                lastCategory = stat.getCategory();
                contentY += CATEGORY_HEIGHT;
            }

            Button button = statButtons.get(i);

            button.setX(panelX + 18);
            button.setY(
                    (int) (contentY - scrollOffset)
            );

            contentY += ROW_HEIGHT;
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor extractor,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(
                extractor,
                mouseX,
                mouseY,
                delta
        );

        extractor.fill(
                0,
                0,
                width,
                height,
                BACKGROUND
        );

        int panelX = (width - PANEL_WIDTH) / 2;

        extractor.fill(
                panelX,
                35,
                panelX + PANEL_WIDTH,
                height - 15,
                PANEL
        );

        extractor.fill(
                panelX,
                35,
                panelX + PANEL_WIDTH,
                36,
                BORDER
        );

        extractor.text(
                font,
                "Stats",
                panelX + 20,
                48,
                TEXT,
                true
        );

        extractor.text(
                font,
                "Choose which statistics appear on the HUD.",
                panelX + 20,
                65,
                TEXT_MUTED,
                false
        );

        int listTop = 35 + HEADER_HEIGHT;
        int listBottom = height - BOTTOM_HEIGHT;

        extractor.enableScissor(
                panelX + 1,
                listTop,
                panelX + PANEL_WIDTH - 1,
                listBottom
        );

        int contentY = listTop;
        String lastCategory = null;

        for (StatsStat stat : visibleStats) {

            if (!stat.getCategory().equals(lastCategory)) {
                lastCategory = stat.getCategory();

                int categoryY =
                        (int) (contentY - scrollOffset);

                extractor.text(
                        font,
                        stat.getCategory(),
                        panelX + 24,
                        categoryY + 7,
                        PURPLE,
                        true
                );

                contentY += CATEGORY_HEIGHT;
            }

            int rowY =
                    (int) (contentY - scrollOffset);

            boolean enabled =
                    StatsManager.isEnabled(stat);

            boolean hovered =
                    mouseX >= panelX + 18
                            && mouseX <= panelX + PANEL_WIDTH - 18
                            && mouseY >= rowY
                            && mouseY <= rowY + ROW_HEIGHT;

            if (hovered) {
                extractor.fill(
                        panelX + 18,
                        rowY,
                        panelX + PANEL_WIDTH - 18,
                        rowY + ROW_HEIGHT,
                        PANEL_HOVER
                );
            }

            extractor.text(
                    font,
                    stat.getIcon(),
                    panelX + 28,
                    rowY + 8,
                    PURPLE,
                    false
            );

            extractor.text(
                    font,
                    stat.getDisplayName(),
                    panelX + 50,
                    rowY + 8,
                    TEXT,
                    false
            );

            String state =
                    enabled
                            ? "ON"
                            : "OFF";

            extractor.text(
                    font,
                    state,
                    panelX + PANEL_WIDTH - 62,
                    rowY + 8,
                    enabled ? GREEN : RED,
                    true
            );

            contentY += ROW_HEIGHT;
        }

        extractor.disableScissor();

        double maxScroll = getMaxScroll();

        if (maxScroll > 0) {
            int trackX = panelX + PANEL_WIDTH - 7;
            int trackTop = listTop;
            int trackBottom = listBottom;

            int trackHeight = trackBottom - trackTop;

            int thumbHeight = Math.max(
                    25,
                    (int) (
                            trackHeight
                                    * (
                                    trackHeight
                                            / (double) (
                                            trackHeight + maxScroll
                                    )
                            )
                    )
            );

            int thumbTravel =
                    trackHeight - thumbHeight;

            int thumbY =
                    trackTop
                            + (int) (
                            thumbTravel
                                    * (scrollOffset / maxScroll)
                    );

            extractor.fill(
                    trackX,
                    trackTop,
                    trackX + 3,
                    trackBottom,
                    BORDER
            );

            extractor.fill(
                    trackX,
                    thumbY,
                    trackX + 3,
                    thumbY + thumbHeight,
                    PURPLE
            );
        }

        extractor.fill(
                panelX,
                height - BOTTOM_HEIGHT,
                panelX + PANEL_WIDTH,
                height - BOTTOM_HEIGHT + 1,
                BORDER
        );

        drawDoneButton(
                extractor,
                mouseX,
                mouseY
        );
    }

    private void drawDoneButton(
            GuiGraphicsExtractor extractor,
            int mouseX,
            int mouseY
    ) {
        int panelX = (width - PANEL_WIDTH) / 2;

        int x = panelX + PANEL_WIDTH + 17;
        int y = height - 48;

        int buttonWidth = 90;
        int buttonHeight = 28;

        boolean hovered =
                mouseX >= x
                        && mouseX <= x + buttonWidth
                        && mouseY >= y
                        && mouseY <= y + buttonHeight;

        extractor.fill(
                x,
                y,
                x + buttonWidth,
                y + buttonHeight,
                hovered
                        ? PANEL_HOVER
                        : PANEL
        );

        extractor.fill(
                x,
                y,
                x + buttonWidth,
                y + 2,
                PURPLE
        );

        int textWidth = font.width("Done");

        extractor.text(
                font,
                "Done",
                x + (buttonWidth - textWidth) / 2,
                y + 9,
                hovered
                        ? TEXT
                        : TEXT_SECONDARY,
                true
        );
    }

    @Override
    public void onClose() {
        returnToParent();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}