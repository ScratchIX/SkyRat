package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import io.github.scratchix.skyrat.client.core.skyblock.SkyblockDataManager;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockDungeonData;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockScoreboardData;
import io.github.scratchix.skyrat.client.core.widget.Widget;
import io.github.scratchix.skyrat.client.core.widget.WidgetEditorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.Locale;

public final class DungeonTimerWidget implements Widget {

    private static final int WIDTH = 208;

    private static final int BACKGROUND = 0x55101014;
    private static final int BORDER = 0xFF292932;
    private static final int ACCENT = 0xFF9B5CFF;
    private static final int TEXT = 0xFFF2F2F5;
    private static final int SECONDARY = 0xFF8E8E98;
    private static final int FASTER = 0xFF65D68A;
    private static final int SLOWER = 0xFFFF7777;

    private static final int HEADER_HEIGHT = 18;
    private static final int ROW_HEIGHT = 11;

    private final DungeonTimerModule module;

    public DungeonTimerWidget(DungeonTimerModule module) {
        if (module == null) {
            throw new IllegalArgumentException(
                    "Dungeon timer module cannot be null."
            );
        }

        this.module = module;
    }

    @Override
    public String getId() {
        return "dungeons.timer";
    }

    @Override
    public int getDefaultX() {
        Minecraft client = Minecraft.getInstance();

        if (client.getWindow() == null) {
            return 400;
        }

        return client.getWindow().getGuiScaledWidth() / 2 - WIDTH / 2;
    }

    @Override
    public int getDefaultY() {
        Minecraft client = Minecraft.getInstance();

        if (client.getWindow() == null) {
            return 300;
        }

        return client.getWindow().getGuiScaledHeight() / 2;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        if (WidgetEditorScreen.isOpen()) {
            return getActiveHeight(DungeonStage.getStagesForFloor(DungeonFloor.F7));
        }

        DungeonTimer timer = module.getTimer();

        if (!timer.isRunning()) {
            return 39;
        }

        return getActiveHeight(timer.getActiveStages());
    }

    private static int getActiveHeight(List<DungeonStage> stages) {
        return 65 + stages.size() * ROW_HEIGHT;
    }

    @Override
    public boolean isVisible() {
        if (!module.isEnabled()) {
            return false;
        }

        if (WidgetEditorScreen.isOpen()) {
            return true;
        }

        if (!SkyblockDataManager.isOnHypixel()) {
            return false;
        }

        DungeonTimer timer = module.getTimer();

        // During a run, require a currently detected Catacombs floor.
        if (timer.isRunning()) {
            return SkyblockDungeonData.hasCurrentFloor();
        }

        // Outside a run, show only the waiting state in Dungeon Hub.
        for (String line : SkyblockScoreboardData.getLines()) {
            if (line.contains("Dungeon Hub")) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void render(
            GuiGraphicsExtractor extractor,
            int x,
            int y
    ) {
        renderInternal(extractor, x, y, false);
    }

    @Override
    public void renderPreview(
            GuiGraphicsExtractor extractor,
            int x,
            int y
    ) {
        renderInternal(extractor, x, y, true);
    }

    private void renderInternal(
            GuiGraphicsExtractor extractor,
            int x,
            int y,
            boolean preview
    ) {
        Minecraft client = Minecraft.getInstance();

        DungeonTimer timer = module.getTimer();

        DungeonRun run = preview ? null : timer.getActiveRun();

        DungeonFloor floor = preview
                ? DungeonFloor.F7
                : timer.getActiveFloor();

        List<DungeonStage> stages = preview
                ? DungeonStage.getStagesForFloor(DungeonFloor.F7)
                : timer.getActiveStages();

        boolean active = preview || run != null && floor != null;

        int height = active
                ? getActiveHeight(stages)
                : 39;

        drawBackground(extractor, x, y, height);

        drawText(
                extractor,
                client,
                "Dungeon Timer",
                x + 7,
                y + 5,
                ACCENT
        );

        if (!active) {
            drawText(
                    extractor,
                    client,
                    "Waiting for dungeon...",
                    x + 7,
                    y + 22,
                    SECONDARY
            );

            return;
        }

        DungeonRecords records =
                module.getRecordsManager().getRecords(floor);

        long totalTime = preview
                ? 154_560_000_000L
                : timer.getElapsedNanos();

        int contentY = y + HEADER_HEIGHT;

        drawText(
                extractor,
                client,
                floor.getDisplayName(),
                x + 7,
                contentY,
                TEXT
        );

        drawRightText(
                extractor,
                client,
                formatTime(totalTime),
                x + WIDTH - 7,
                contentY,
                TEXT
        );

        contentY += ROW_HEIGHT;

        drawText(
                extractor,
                client,
                "Total PB",
                x + 7,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                formatPersonalBest(
                        records.getTotalPersonalBestNanos()
                ),
                x + WIDTH - 7,
                contentY,
                SECONDARY
        );

        contentY += ROW_HEIGHT;

        drawText(
                extractor,
                client,
                "Best Possible",
                x + 7,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                formatBestPossible(records, stages),
                x + WIDTH - 7,
                contentY,
                SECONDARY
        );

        contentY += 13;

        drawText(
                extractor,
                client,
                "Stage",
                x + 7,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                "Time",
                x + WIDTH - 56,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                "Delta",
                x + WIDTH - 7,
                contentY,
                SECONDARY
        );

        contentY += 9;

        extractor.fill(
                x + 7,
                contentY - 2,
                x + WIDTH - 7,
                contentY - 1,
                BORDER
        );

        int stageIndex = 0;

        for (DungeonStage stage : stages) {
            long stageTime;

            if (preview) {
                stageTime = (stageIndex + 1L) * 1_230_000_000L;
            } else {
                stageTime = run.getStageTimeNanos(stage);
            }

            long stagePersonalBest =
                    records.getStagePersonalBestNanos(stage);

            String timeText = stageTime > 0L
                    ? formatTime(stageTime)
                    : "--";

            String deltaText = formatDelta(
                    stageTime,
                    stagePersonalBest
            );

            int deltaColor = getDeltaColor(
                    stageTime,
                    stagePersonalBest
            );

            boolean currentStage = preview
                    ? stageIndex == 3
                    : stage == timer.getCurrentStage();

            int stageColor = currentStage ? ACCENT : TEXT;

            drawText(
                    extractor,
                    client,
                    stage.getDisplayName(),
                    x + 7,
                    contentY,
                    stageColor
            );

            drawRightText(
                    extractor,
                    client,
                    timeText,
                    x + WIDTH - 56,
                    contentY,
                    TEXT
            );

            drawRightText(
                    extractor,
                    client,
                    deltaText,
                    x + WIDTH - 7,
                    contentY,
                    deltaColor
            );

            contentY += ROW_HEIGHT;
            stageIndex++;
        }
    }

    private static void drawBackground(
            GuiGraphicsExtractor extractor,
            int x,
            int y,
            int height
    ) {
        extractor.fill(
                x,
                y,
                x + WIDTH,
                y + height,
                BACKGROUND
        );

        extractor.fill(
                x,
                y,
                x + 2,
                y + height,
                ACCENT
        );

        extractor.fill(
                x + 2,
                y,
                x + WIDTH,
                y + 1,
                BORDER
        );
    }

    private static void drawText(
            GuiGraphicsExtractor extractor,
            Minecraft client,
            String value,
            int x,
            int y,
            int color
    ) {
        extractor.text(
                client.font,
                value,
                x,
                y,
                color,
                false
        );
    }

    private static void drawRightText(
            GuiGraphicsExtractor extractor,
            Minecraft client,
            String value,
            int rightX,
            int y,
            int color
    ) {
        drawText(
                extractor,
                client,
                value,
                rightX - client.font.width(value),
                y,
                color
        );
    }

    private static String formatPersonalBest(long nanos) {
        if (nanos >= DungeonRecords.INITIAL_PERSONAL_BEST_NANOS) {
            return "--";
        }

        return formatTime(nanos);
    }

    private static String formatBestPossible(
            DungeonRecords records,
            List<DungeonStage> stages
    ) {
        for (DungeonStage stage : stages) {
            if (records.getStagePersonalBestNanos(stage)
                    >= DungeonRecords.INITIAL_PERSONAL_BEST_NANOS) {
                return "--";
            }
        }

        return formatTime(records.getBestPossibleNanos(stages));
    }

    private static String formatDelta(
            long stageTime,
            long personalBest
    ) {
        if (stageTime <= 0L
                || personalBest >= DungeonRecords.INITIAL_PERSONAL_BEST_NANOS) {
            return "--";
        }

        long delta = stageTime - personalBest;

        if (delta == 0L) {
            return "±0.00";
        }

        String sign = delta < 0L ? "-" : "+";

        return sign + formatSeconds(Math.abs(delta));
    }

    private static int getDeltaColor(
            long stageTime,
            long personalBest
    ) {
        if (stageTime <= 0L
                || personalBest >= DungeonRecords.INITIAL_PERSONAL_BEST_NANOS) {
            return SECONDARY;
        }

        if (stageTime < personalBest) {
            return FASTER;
        }

        if (stageTime > personalBest) {
            return SLOWER;
        }

        return SECONDARY;
    }

    private static String formatTime(long nanos) {
        boolean negative = nanos < 0L;
        long centiseconds = Math.abs(nanos / 10_000_000L);

        long minutes = centiseconds / 6_000L;
        long seconds = (centiseconds / 100L) % 60L;
        long fraction = centiseconds % 100L;

        return String.format(
                Locale.ROOT,
                "%s%d:%02d.%02d",
                negative ? "-" : "",
                minutes,
                seconds,
                fraction
        );
    }

    private static String formatSeconds(long nanos) {
        return String.format(
                Locale.ROOT,
                "%.2f",
                nanos / 1_000_000_000.0
        );
    }
}
