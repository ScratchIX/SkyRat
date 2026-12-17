package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import java.util.List;

public enum DungeonStage {

    BLOOD_OPEN("Blood Open"),
    BLOOD_CLEAR("Blood Clear"),
    PORTAL_ENTRY("Portal Entry"),

    BONZO_SIKE("Bonzo's Sike"),
    SCARF_MINIONS("Scarf's minions"),
    THE_GUARDIANS("The Guardians"),
    THE_PROFESSOR("The Professor"),

    TERRACOTTAS("Terracottas"),
    GIANTS("Giants"),

    MAXOR("Maxor"),
    STORM("Storm"),
    TERMINALS("Terminals"),
    GOLDOR("Goldor"),
    NECRON("Necron"),

    CLEARED("Cleared");

    private static final List<DungeonStage> COMMON_STAGES = List.of(
            BLOOD_OPEN,
            BLOOD_CLEAR,
            PORTAL_ENTRY
    );

    private final String displayName;

    DungeonStage(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static List<DungeonStage> getStagesForFloor(DungeonFloor floor) {
        if (floor == null) {
            return List.of();
        }

        return switch (floor.getFloorNumber()) {
            case 1 -> List.of(
                    BLOOD_OPEN,
                    BLOOD_CLEAR,
                    PORTAL_ENTRY,
                    BONZO_SIKE,
                    CLEARED
            );

            case 2 -> List.of(
                    BLOOD_OPEN,
                    BLOOD_CLEAR,
                    PORTAL_ENTRY,
                    SCARF_MINIONS,
                    CLEARED
            );

            case 3 -> List.of(
                    BLOOD_OPEN,
                    BLOOD_CLEAR,
                    PORTAL_ENTRY,
                    THE_GUARDIANS,
                    THE_PROFESSOR,
                    CLEARED
            );

            case 4, 5 -> List.of(
                    BLOOD_OPEN,
                    BLOOD_CLEAR,
                    PORTAL_ENTRY,
                    CLEARED
            );

            case 6 -> List.of(
                    BLOOD_OPEN,
                    BLOOD_CLEAR,
                    PORTAL_ENTRY,
                    TERRACOTTAS,
                    GIANTS,
                    CLEARED
            );

            case 7 -> List.of(
                    BLOOD_OPEN,
                    BLOOD_CLEAR,
                    PORTAL_ENTRY,
                    MAXOR,
                    STORM,
                    TERMINALS,
                    GOLDOR,
                    NECRON,
                    CLEARED
            );

            default -> COMMON_STAGES;
        };
    }
}
