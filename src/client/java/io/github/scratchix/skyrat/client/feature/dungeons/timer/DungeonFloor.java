package io.github.scratchix.skyrat.client.feature.dungeons.timer;

public enum DungeonFloor {

    F1(1, false),
    F2(2, false),
    F3(3, false),
    F4(4, false),
    F5(5, false),
    F6(6, false),
    F7(7, false),

    M1(1, true),
    M2(2, true),
    M3(3, true),
    M4(4, true),
    M5(5, true),
    M6(6, true),
    M7(7, true);

    private final int floorNumber;
    private final boolean masterMode;

    DungeonFloor(int floorNumber, boolean masterMode) {
        this.floorNumber = floorNumber;
        this.masterMode = masterMode;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public boolean isMasterMode() {
        return masterMode;
    }

    public String getDisplayName() {
        return (masterMode ? "M" : "F") + floorNumber;
    }

    public boolean usesStageSplits() {
        return true;
    }

    public DungeonFloor getNormalCounterpart() {
        return values()[floorNumber - 1];
    }

    public DungeonFloor getMasterCounterpart() {
        return values()[floorNumber + 6];
    }

    public static DungeonFloor fromFloor(
            int floorNumber,
            boolean masterMode
    ) {
        if (floorNumber < 1 || floorNumber > 7) {
            return null;
        }

        return values()[
                (masterMode ? 7 : 0) + floorNumber - 1
                ];
    }
}
