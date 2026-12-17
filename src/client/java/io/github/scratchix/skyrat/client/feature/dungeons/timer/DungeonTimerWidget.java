package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import io.github.scratchix.skyrat.client.core.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.Locale;

public final class DungeonTimerWidget implements Widget {

    private static final int WIDTH = 230;

    private static final int BACKGROUND = 0xCC101014;
    private static final int BORDER = 0xFF292932;
    private static final int ACCENT = 0xFF9B5CFF;
    private static final int TEXT = 0xFFF2F2F5;
    private static final int SECONDARY = 0xFF8E8E98;
    private static final int FASTER = 0xFF65D68A;
    private static final int SLOWER = 0xFFFF7777;

    private static final int HEADER_HEIGHT = 20;
    private static final int ROW_HEIGHT = 13;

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
        DungeonTimer timer = module.getTimer();

        if (!timer.isRunning()) {
            return 45;
        }

        return 72 + timer.getActiveStages().size() * ROW_HEIGHT;
    }

    @Override
    public boolean isVisible() {
        return module.isEnabled();
    }

    @Override
    public void render(
            GuiGraphicsExtractor extractor,
            int x,
            int y
    ) {
        Minecraft client = Minecraft.getInstance();

        DungeonTimer timer = module.getTimer();
        DungeonRun run = timer.getActiveRun();
        DungeonFloor floor = timer.getActiveFloor();

        int height = getHeight();

        drawBackground(extractor, x, y, height);

        drawText(
                extractor,
                client,
                "Dungeon Timer",
                x + 8,
                y + 6,
                ACCENT
        );

        if (run == null || floor == null) {
            drawText(
                    extractor,
                    client,
                    "Waiting for dungeon...",
                    x + 8,
                    y + 25,
                    SECONDARY
            );

            return;
        }

        DungeonRecords records =
                module.getRecordsManager().getRecords(floor);

        List<DungeonStage> stages =
                timer.getActiveStages();

        long totalTime = timer.getElapsedNanos();

        int contentY = y + HEADER_HEIGHT;

        drawText(
                extractor,
                client,
                floor.getDisplayName(),
                x + 8,
                contentY,
                TEXT
        );

        drawRightText(
                extractor,
                client,
                formatTime(totalTime),
                x + WIDTH - 8,
                contentY,
                TEXT
        );

        contentY += 13;

        drawText(
                extractor,
                client,
                "Total PB",
                x + 8,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                formatPersonalBest(
                        records.getTotalPersonalBestNanos()
                ),
                x + WIDTH - 8,
                contentY,
                SECONDARY
        );

        contentY += 13;

        drawText(
                extractor,
                client,
                "Best Possible",
                x + 8,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                formatBestPossible(records, stages),
                x + WIDTH - 8,
                contentY,
                SECONDARY
        );

        contentY += 17;

        drawText(
                extractor,
                client,
                "Stage",
                x + 8,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                "Time",
                x + WIDTH - 82,
                contentY,
                SECONDARY
        );

        drawRightText(
                extractor,
                client,
                "Delta",
                x + WIDTH - 8,
                contentY,
                SECONDARY
        );

        contentY += 12;

        extractor.fill(
                x + 8,
                contentY - 3,
                x + WIDTH - 8,
                contentY - 2,
                BORDER
        );

        for (DungeonStage stage : stages) {
            long stageTime =
                    run.getStageTimeNanos(stage);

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

            int stageColor =
                    stage == timer.getCurrentStage()
                            ? ACCENT
                            : TEXT;

            drawText(
                    extractor,
                    client,
                    stage.getDisplayName(),
                    x + 8,
                    contentY,
                    stageColor
            );

            drawRightText(
                    extractor,
                    client,
                    timeText,
                    x + WIDTH - 82,
                    contentY,
                    TEXT
            );

            drawRightText(
                    extractor,
                    client,
                    deltaText,
                    x + WIDTH - 8,
                    contentY,
                    deltaColor
            );

            contentY += ROW_HEIGHT;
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
        long centiseconds = nanos / 10_000_000L;

        long minutes = centiseconds / 6_000L;
        long seconds = (centiseconds / 100L) % 60L;
        long fraction = centiseconds % 100L;

        return String.format(
                Locale.ROOT,
                "%d:%02d.%02d",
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
