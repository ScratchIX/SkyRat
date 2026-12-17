package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class DungeonTimer {

    private static final long COUNTDOWN_OFFSET_NANOS =
            1_000_000_000L;

    private static final Pattern DUNGEON_COMPLETED = Pattern.compile(
            "^\\s*☠ Defeated (.+) in 0?([\\dhms ]+?)\\s*(\\(NEW RECORD!\\))?$"
    );

    private final DungeonRecordsManager recordsManager;

    private DungeonRun activeRun;
    private List<DungeonStage> activeStages = List.of();
    private int currentStageIndex = -1;

    public DungeonTimer(DungeonRecordsManager recordsManager) {
        this.recordsManager = Objects.requireNonNull(
                recordsManager,
                "recordsManager"
        );
    }

    public boolean startRun(DungeonFloor floor) {
        return startRun(floor, System.nanoTime());
    }

    public boolean startRun(DungeonFloor floor, long nowNanos) {
        // A new countdown always discards the previous run.
        cancelRun();

        if (floor == null) {
            return false;
        }

        List<DungeonStage> stages =
                DungeonStage.getStagesForFloor(floor);

        if (stages.isEmpty()) {
            return false;
        }

        // The run's clock begins one second in the future.
        // This displays -1.00 immediately, then reaches 0.00.
        activeRun = new DungeonRun(
                floor,
                nowNanos + COUNTDOWN_OFFSET_NANOS
        );

        activeStages = stages;
        currentStageIndex = -1;

        return true;
    }

    public boolean onChatMessage(String message) {
        return onChatMessage(message, System.nanoTime());
    }

    public boolean onChatMessage(String message, long nowNanos) {
        if (activeRun == null || activeRun.isComplete()
                || message == null || message.isBlank()) {
            return false;
        }

        // Completion always ends the active run.
        // PB eligibility is checked separately.
        if (DUNGEON_COMPLETED.matcher(message).matches()) {
            return completeRun(nowNanos);
        }

        DungeonStage detectedStage =
                DungeonStageDetector.detectStage(
                        activeRun.getFloor(),
                        message
                );

        if (detectedStage == null) {
            return false;
        }

        return advanceToStage(detectedStage, nowNanos);
    }

    private boolean advanceToStage(
            DungeonStage stage,
            long nowNanos
    ) {
        int stageIndex = activeStages.indexOf(stage);

        // Ignore unknown, duplicate, or out-of-order stages.
        // Missing an earlier chat trigger must not block later splits.
        if (stageIndex < 0 || stageIndex <= currentStageIndex) {
            return false;
        }

        activeRun.startStage(stage, nowNanos);
        currentStageIndex = stageIndex;

        return true;
    }

    public boolean completeRun() {
        return completeRun(System.nanoTime());
    }

    public boolean completeRun(long nowNanos) {
        if (activeRun == null || activeRun.isComplete()) {
            return false;
        }

        boolean reachedClearedStage =
                !activeStages.isEmpty()
                        && currentStageIndex == activeStages.size() - 1
                        && activeStages.get(currentStageIndex)
                        == DungeonStage.CLEARED;

        activeRun.complete(nowNanos);

        // A PB requires both the final Cleared split and this
        // authoritative dungeon completion message.
        if (reachedClearedStage) {
            recordsManager.recordCompletedRun(activeRun);
        }

        // Always discard the run after completion, even if it
        // did not qualify for a PB.
        cancelRun();

        return true;
    }

    public void cancelRun() {
        activeRun = null;
        activeStages = List.of();
        currentStageIndex = -1;
    }

    public boolean isRunning() {
        return activeRun != null && !activeRun.isComplete();
    }

    public DungeonRun getActiveRun() {
        return activeRun;
    }

    public DungeonFloor getActiveFloor() {
        return activeRun == null ? null : activeRun.getFloor();
    }

    public DungeonStage getCurrentStage() {
        if (!isRunning() || currentStageIndex < 0) {
            return null;
        }

        return activeStages.get(currentStageIndex);
    }

    public DungeonStage getNextStage() {
        if (!isRunning()) {
            return null;
        }

        int nextIndex = currentStageIndex + 1;

        if (nextIndex >= activeStages.size()) {
            return null;
        }

        return activeStages.get(nextIndex);
    }

    public List<DungeonStage> getActiveStages() {
        return activeStages;
    }

    public long getElapsedNanos() {
        if (!isRunning()) {
            return 0L;
        }

        return activeRun.getElapsedNanos();
    }
}
