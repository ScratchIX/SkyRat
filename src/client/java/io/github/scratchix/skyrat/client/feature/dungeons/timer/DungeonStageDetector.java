package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import java.util.regex.Pattern;

public final class DungeonStageDetector {

    private static final Pattern BLOOD_OPEN = Pattern.compile(
            "^(?:"
                    + "\\[NPC\\] Mort: Here, I found this map when I first entered the dungeon\\."
                    + "|\\[NPC\\] Mort: Right-click the Orb for spells, and Left-click \\(or Drop\\) to use your Ultimate!"
                    + ")$"
    );

    private static final Pattern BLOOD_CLEAR = Pattern.compile(
            "^(?:"
                    + "\\[BOSS\\] The Watcher: (?:Congratulations, you made it through the Entrance\\.|"
                    + "Ah, you've finally arrived\\.|"
                    + "Ah, we meet again\\.\\.\\.|"
                    + "So you made it this far\\.\\.\\. interesting\\.|"
                    + "You've managed to scratch and claw your way here, eh\\?|"
                    + "I'm starting to get tired of seeing you around here\\.\\.\\.|"
                    + "Oh\\.\\. hello\\?|"
                    + "Things feel a little more roomy now, eh\\?)"
                    + "|The BLOOD DOOR has been opened!"
                    + ")$"
    );

    private static final Pattern PORTAL_ENTRY = Pattern.compile(
            "^\\[BOSS\\] The Watcher: You have proven yourself\\. You may pass\\.$"
    );

    private static final Pattern F1_BONZO_SIKE = Pattern.compile(
            "^\\[BOSS\\] Bonzo: Gratz for making it this far, but I'm basically unbeatable\\.$"
    );

    private static final Pattern F1_CLEARED = Pattern.compile(
            "^\\[BOSS\\] Bonzo: Oh I'm dead!$"
    );

    private static final Pattern F2_SCARF_MINIONS = Pattern.compile(
            "^\\[BOSS\\] Scarf: This is where the journey ends for you, Adventurers\\.$"
    );

    private static final Pattern F2_CLEARED = Pattern.compile(
            "^\\[BOSS\\] Scarf: Did you forget\\? I was taught by the best! Let's dance\\.$"
    );

    private static final Pattern F3_GUARDIANS = Pattern.compile(
            "^\\[BOSS\\] The Professor: I was burdened with terrible news recently\\.\\.\\.$"
    );

    private static final Pattern F3_PROFESSOR = Pattern.compile(
            "^\\[BOSS\\] The Professor: Oh\\? You found my Guardians' one weakness\\?$"
    );

    private static final Pattern F3_CLEARED = Pattern.compile(
            "^\\[BOSS\\] The Professor: What\\?! My Guardian power is unbeatable!$"
    );

    private static final Pattern F4_CLEARED = Pattern.compile(
            "^\\[BOSS\\] Thorn: Welcome Adventurers! I am Thorn, the Spirit! And host of the Vegan Trials!$"
    );

    private static final Pattern F5_CLEARED = Pattern.compile(
            "^\\[BOSS\\] Livid: Welcome, you've arrived right on time\\. I am Livid, the Master of Shadows\\.$"
    );

    private static final Pattern F6_TERRACOTTAS = Pattern.compile(
            "^\\[BOSS\\] Sadan: So you made it all the way here\\.\\.\\. Now you wish to defy me\\? Sadan\\?!$"
    );

    private static final Pattern F6_GIANTS = Pattern.compile(
            "^\\[BOSS\\] Sadan: ENOUGH!$"
    );

    private static final Pattern F6_CLEARED = Pattern.compile(
            "^\\[BOSS\\] Sadan: You did it\\. I understand now, you have earned my respect\\.$"
    );

    private static final Pattern F7_MAXOR = Pattern.compile(
            "^\\[BOSS\\] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!$"
    );

    private static final Pattern F7_STORM = Pattern.compile(
            "^\\[BOSS\\] Storm: Pathetic Maxor, just like expected\\.$"
    );

    private static final Pattern F7_TERMINALS = Pattern.compile(
            "^\\[BOSS\\] Goldor: Who dares trespass into my domain\\?$"
    );

    private static final Pattern F7_GOLDOR = Pattern.compile(
            "^The Core entrance is opening!$"
    );

    private static final Pattern F7_NECRON = Pattern.compile(
            "^\\[BOSS\\] Necron: You went further than any human before, congratulations\\.$"
    );

    // Odin uses this event as the final dungeon split.
    // SkyRat labels the stage "Cleared"; it is not a separate Wither King stage.
    private static final Pattern F7_CLEARED = Pattern.compile(
            "^\\[BOSS\\] Wither King: You\\.\\.\\. again\\?$"
    );

    private DungeonStageDetector() {
    }

    public static DungeonStage detectStage(
            DungeonFloor floor,
            String message
    ) {
        if (floor == null || message == null || message.isBlank()) {
            return null;
        }

        if (BLOOD_OPEN.matcher(message).matches()) {
            return DungeonStage.BLOOD_OPEN;
        }

        if (BLOOD_CLEAR.matcher(message).matches()) {
            return DungeonStage.BLOOD_CLEAR;
        }

        if (PORTAL_ENTRY.matcher(message).matches()) {
            return DungeonStage.PORTAL_ENTRY;
        }

        return switch (floor.getFloorNumber()) {
            case 1 -> detectF1(message);
            case 2 -> detectF2(message);
            case 3 -> detectF3(message);
            case 4 -> detectF4(message);
            case 5 -> detectF5(message);
            case 6 -> detectF6(message);
            case 7 -> detectF7(message);
            default -> null;
        };
    }

    private static DungeonStage detectF1(String message) {
        if (F1_BONZO_SIKE.matcher(message).matches()) {
            return DungeonStage.BONZO_SIKE;
        }

        if (F1_CLEARED.matcher(message).matches()) {
            return DungeonStage.CLEARED;
        }

        return null;
    }

    private static DungeonStage detectF2(String message) {
        if (F2_SCARF_MINIONS.matcher(message).matches()) {
            return DungeonStage.SCARF_MINIONS;
        }

        if (F2_CLEARED.matcher(message).matches()) {
            return DungeonStage.CLEARED;
        }

        return null;
    }

    private static DungeonStage detectF3(String message) {
        if (F3_GUARDIANS.matcher(message).matches()) {
            return DungeonStage.THE_GUARDIANS;
        }

        if (F3_PROFESSOR.matcher(message).matches()) {
            return DungeonStage.THE_PROFESSOR;
        }

        if (F3_CLEARED.matcher(message).matches()) {
            return DungeonStage.CLEARED;
        }

        return null;
    }

    private static DungeonStage detectF4(String message) {
        return F4_CLEARED.matcher(message).matches()
                ? DungeonStage.CLEARED
                : null;
    }

    private static DungeonStage detectF5(String message) {
        return F5_CLEARED.matcher(message).matches()
                ? DungeonStage.CLEARED
                : null;
    }

    private static DungeonStage detectF6(String message) {
        if (F6_TERRACOTTAS.matcher(message).matches()) {
            return DungeonStage.TERRACOTTAS;
        }

        if (F6_GIANTS.matcher(message).matches()) {
            return DungeonStage.GIANTS;
        }

        if (F6_CLEARED.matcher(message).matches()) {
            return DungeonStage.CLEARED;
        }

        return null;
    }

    private static DungeonStage detectF7(String message) {
        if (F7_MAXOR.matcher(message).matches()) {
            return DungeonStage.MAXOR;
        }

        if (F7_STORM.matcher(message).matches()) {
            return DungeonStage.STORM;
        }

        if (F7_TERMINALS.matcher(message).matches()) {
            return DungeonStage.TERMINALS;
        }

        if (F7_GOLDOR.matcher(message).matches()) {
            return DungeonStage.GOLDOR;
        }

        if (F7_NECRON.matcher(message).matches()) {
            return DungeonStage.NECRON;
        }

        if (F7_CLEARED.matcher(message).matches()) {
            return DungeonStage.CLEARED;
        }

        return null;
    }
}
