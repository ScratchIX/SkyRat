
package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DungeonRecords {

    public static final long INITIAL_PERSONAL_BEST_NANOS =
            9_999_000_000_000L;

    private final DungeonFloor floor;

    private long totalPersonalBestNanos =
            INITIAL_PERSONAL_BEST_NANOS;

    private final Map<DungeonStage, Long> stagePersonalBestsNanos =
            new EnumMap<>(DungeonStage.class);

    public DungeonRecords(DungeonFloor floor) {
        this.floor = Objects.requireNonNull(floor, "floor");

        for (DungeonStage stage : DungeonStage.getStagesForFloor(floor)) {
            stagePersonalBestsNanos.put(
                    stage,
                    INITIAL_PERSONAL_BEST_NANOS
            );
        }
    }

    public DungeonFloor getFloor() {
        return floor;
    }

    public long getTotalPersonalBestNanos() {
        return totalPersonalBestNanos;
    }

    public long getStagePersonalBestNanos(DungeonStage stage) {
        Objects.requireNonNull(stage, "stage");

        return stagePersonalBestsNanos.getOrDefault(
                stage,
                INITIAL_PERSONAL_BEST_NANOS
        );
    }

    public Map<DungeonStage, Long> getStagePersonalBestsNanos() {
        return Collections.unmodifiableMap(
                new EnumMap<>(stagePersonalBestsNanos)
        );
    }

    public long getBestPossibleNanos(List<DungeonStage> applicableStages) {
        Objects.requireNonNull(applicableStages, "applicableStages");

        long bestPossible = 0L;

        for (DungeonStage stage : applicableStages) {
            bestPossible += getStagePersonalBestNanos(stage);
        }

        return bestPossible;
    }

    public boolean updateFromRun(DungeonRun run) {
        Objects.requireNonNull(run, "run");

        if (!run.isComplete() || run.getFloor() != floor) {
            return false;
        }

        boolean improved = false;

        long totalTime = run.getElapsedNanos();

        if (totalTime < totalPersonalBestNanos) {
            totalPersonalBestNanos = totalTime;
            improved = true;
        }

        Map<DungeonStage, Long> completedStageTimes =
                run.getStageTimesNanos();

        for (Map.Entry<DungeonStage, Long> entry
                : completedStageTimes.entrySet()) {

            DungeonStage stage = entry.getKey();
            long stageTime = entry.getValue();

            Long previousBest = stagePersonalBestsNanos.get(stage);

            if (previousBest != null && stageTime < previousBest) {
                stagePersonalBestsNanos.put(stage, stageTime);
                improved = true;
            }
        }

        return improved;
    }

    public void setTotalPersonalBestNanos(long timeNanos) {
        if (timeNanos < 0L) {
            throw new IllegalArgumentException(
                    "Personal best cannot be negative"
            );
        }

        totalPersonalBestNanos = timeNanos;
    }

    public void setStagePersonalBestNanos(
            DungeonStage stage,
            long timeNanos
    ) {
        Objects.requireNonNull(stage, "stage");

        if (timeNanos < 0L) {
            throw new IllegalArgumentException(
                    "Personal best cannot be negative"
            );
        }

        if (!stagePersonalBestsNanos.containsKey(stage)) {
            throw new IllegalArgumentException(
                    "Stage " + stage + " is not applicable to " + floor
            );
        }

        stagePersonalBestsNanos.put(stage, timeNanos);
    }
}
