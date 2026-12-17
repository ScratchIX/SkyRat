
package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class DungeonFloorStages {

    private static final Map<DungeonFloor, List<DungeonStage>> STAGES =
            new EnumMap<>(DungeonFloor.class);

    static {
        List<DungeonStage> commonStages = List.of(
                DungeonStage.BLOOD_OPEN,
                DungeonStage.BLOOD_CLEAR,
                DungeonStage.PORTAL_ENTRY
        );

        define(
                commonStages,
                DungeonStage.BONZO_SIKE,
                DungeonFloor.F1,
                DungeonFloor.M1
        );

        define(
                commonStages,
                DungeonStage.SCARF_MINIONS,
                DungeonFloor.F2,
                DungeonFloor.M2
        );

        define(
                commonStages,
                DungeonStage.THE_GUARDIANS,
                DungeonStage.THE_PROFESSOR,
                DungeonFloor.F3,
                DungeonFloor.M3
        );

        define(
                commonStages,
                DungeonFloor.F4,
                DungeonFloor.M4
        );

        define(
                commonStages,
                DungeonFloor.F5,
                DungeonFloor.M5
        );

        define(
                commonStages,
                DungeonStage.TERRACOTTAS,
                DungeonStage.GIANTS,
                DungeonFloor.F6,
                DungeonFloor.M6
        );

        define(
                commonStages,
                DungeonStage.MAXOR,
                DungeonStage.STORM,
                DungeonStage.TERMINALS,
                DungeonStage.GOLDOR,
                DungeonStage.NECRON,
                DungeonFloor.F7,
                DungeonFloor.M7
        );
    }

    private DungeonFloorStages() {
    }

    private static void define(
            List<DungeonStage> commonStages,
            DungeonStage... additionalStages
    ) {
        throw new UnsupportedOperationException(
                "Floor definitions require at least one floor"
        );
    }

    private static void define(
            List<DungeonStage> commonStages,
            DungeonFloor... floors
    ) {
        for (DungeonFloor floor : floors) {
            STAGES.put(
                    floor,
                    createStageList(commonStages)
            );
        }
    }

    private static void define(
            List<DungeonStage> commonStages,
            DungeonStage firstAdditionalStage,
            DungeonFloor firstFloor,
            DungeonFloor secondFloor
    ) {
        List<DungeonStage> stages = new java.util.ArrayList<>(commonStages);
        stages.add(firstAdditionalStage);
        stages.add(DungeonStage.CLEARED);

        List<DungeonStage> immutableStages = List.copyOf(stages);

        STAGES.put(firstFloor, immutableStages);
        STAGES.put(secondFloor, immutableStages);
    }

    private static void define(
            List<DungeonStage> commonStages,
            DungeonStage firstAdditionalStage,
            DungeonStage secondAdditionalStage,
            DungeonFloor firstFloor,
            DungeonFloor secondFloor
    ) {
        List<DungeonStage> stages = new java.util.ArrayList<>(commonStages);
        stages.add(firstAdditionalStage);
        stages.add(secondAdditionalStage);
        stages.add(DungeonStage.CLEARED);

        List<DungeonStage> immutableStages = List.copyOf(stages);

        STAGES.put(firstFloor, immutableStages);
        STAGES.put(secondFloor, immutableStages);
    }

    private static void define(
            List<DungeonStage> commonStages,
            DungeonStage firstAdditionalStage,
            DungeonStage secondAdditionalStage,
            DungeonStage thirdAdditionalStage,
            DungeonFloor firstFloor,
            DungeonFloor secondFloor
    ) {
        List<DungeonStage> stages = new java.util.ArrayList<>(commonStages);
        stages.add(firstAdditionalStage);
        stages.add(secondAdditionalStage);
        stages.add(thirdAdditionalStage);
        stages.add(DungeonStage.CLEARED);

        List<DungeonStage> immutableStages = List.copyOf(stages);

        STAGES.put(firstFloor, immutableStages);
        STAGES.put(secondFloor, immutableStages);
    }

    private static void define(
            List<DungeonStage> commonStages,
            DungeonStage firstAdditionalStage,
            DungeonStage secondAdditionalStage,
            DungeonStage thirdAdditionalStage,
            DungeonStage fourthAdditionalStage,
            DungeonStage fifthAdditionalStage,
            DungeonFloor firstFloor,
            DungeonFloor secondFloor
    ) {
        List<DungeonStage> stages = new java.util.ArrayList<>(commonStages);
        stages.add(firstAdditionalStage);
        stages.add(secondAdditionalStage);
        stages.add(thirdAdditionalStage);
        stages.add(fourthAdditionalStage);
        stages.add(fifthAdditionalStage);
        stages.add(DungeonStage.CLEARED);

        List<DungeonStage> immutableStages = List.copyOf(stages);

        STAGES.put(firstFloor, immutableStages);
        STAGES.put(secondFloor, immutableStages);
    }

    private static List<DungeonStage> createStageList(
            List<DungeonStage> commonStages
    ) {
        List<DungeonStage> stages = new java.util.ArrayList<>(commonStages);
        stages.add(DungeonStage.CLEARED);
        return List.copyOf(stages);
    }

    public static List<DungeonStage> getStages(DungeonFloor floor) {
        if (floor == null) {
            return List.of();
        }

        return STAGES.getOrDefault(floor, List.of());
    }
}
