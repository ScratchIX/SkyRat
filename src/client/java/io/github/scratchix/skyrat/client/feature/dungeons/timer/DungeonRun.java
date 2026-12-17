package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class DungeonRun {

    private final DungeonFloor floor;
    private final long startedAtNanos;

    private final Map<DungeonStage, Long> stageTimesNanos =
            new EnumMap<>(DungeonStage.class);

    private DungeonStage currentStage;
    private long currentStageStartedAtNanos;

    private long completedAtNanos;
    private boolean complete;

    public DungeonRun(DungeonFloor floor) {
        this(floor, System.nanoTime());
    }

    public DungeonRun(DungeonFloor floor, long startedAtNanos) {
        this.floor = Objects.requireNonNull(floor, "floor");
        this.startedAtNanos = startedAtNanos;
    }

    public DungeonFloor getFloor() {
        return floor;
    }

    public long getStartedAtNanos() {
        return startedAtNanos;
    }

    public DungeonStage getCurrentStage() {
        return currentStage;
    }

    public boolean isComplete() {
        return complete;
    }

    public void startStage(DungeonStage stage) {
        startStage(stage, System.nanoTime());
    }

    public void startStage(DungeonStage stage, long nowNanos) {
        Objects.requireNonNull(stage, "stage");

        if (complete || stage == currentStage) {
            return;
        }

        finishCurrentStage(nowNanos);

        currentStage = stage;
        currentStageStartedAtNanos = nowNanos;
    }

    public void complete() {
        complete(System.nanoTime());
    }

    public void complete(long nowNanos) {
        if (complete) {
            return;
        }

        finishCurrentStage(nowNanos);
        completedAtNanos = nowNanos;
        complete = true;
    }

    public long getElapsedNanos() {
        return getElapsedNanos(System.nanoTime());
    }

    public long getElapsedNanos(long nowNanos) {
        long endTime = complete ? completedAtNanos : nowNanos;

        // Keep negative values during the initial countdown.
        return endTime - startedAtNanos;
    }

    public long getCurrentStageElapsedNanos() {
        return getCurrentStageElapsedNanos(System.nanoTime());
    }

    public long getCurrentStageElapsedNanos(long nowNanos) {
        if (currentStage == null || complete) {
            return 0L;
        }

        return Math.max(
                0L,
                nowNanos - currentStageStartedAtNanos
        );
    }

    public long getStageTimeNanos(DungeonStage stage) {
        return getStageTimeNanos(stage, System.nanoTime());
    }

    public long getStageTimeNanos(
            DungeonStage stage,
            long nowNanos
    ) {
        Objects.requireNonNull(stage, "stage");

        if (stage == currentStage && !complete) {
            return getCurrentStageElapsedNanos(nowNanos);
        }

        return stageTimesNanos.getOrDefault(stage, 0L);
    }

    public Map<DungeonStage, Long> getStageTimesNanos() {
        return getStageTimesNanos(System.nanoTime());
    }

    public Map<DungeonStage, Long> getStageTimesNanos(long nowNanos) {
        Map<DungeonStage, Long> snapshot =
                new EnumMap<>(DungeonStage.class);

        snapshot.putAll(stageTimesNanos);

        if (currentStage != null && !complete) {
            snapshot.put(
                    currentStage,
                    getCurrentStageElapsedNanos(nowNanos)
            );
        }

        return Collections.unmodifiableMap(snapshot);
    }

    private void finishCurrentStage(long nowNanos) {
        if (currentStage == null) {
            return;
        }

        long elapsed = Math.max(
                0L,
                nowNanos - currentStageStartedAtNanos
        );

        stageTimesNanos.put(currentStage, elapsed);
        currentStage = null;
    }
}
