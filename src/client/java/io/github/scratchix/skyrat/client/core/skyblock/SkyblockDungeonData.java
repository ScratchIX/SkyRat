
package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.feature.dungeons.timer.DungeonFloor;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SkyblockDungeonData {

    private static final Pattern FORMATTING =
            Pattern.compile("(?i)§[0-9a-fk-or]");

    private static final Pattern FLOOR_PATTERN =
            Pattern.compile("The Catacombs \\(([FM][1-7])\\)");

    private static DungeonFloor currentFloor = null;

    private SkyblockDungeonData() {
    }

    public static void handleTeamPacket(
            ClientboundSetPlayerTeamPacket packet
    ) {
        if (packet == null) {
            return;
        }

        Optional<ClientboundSetPlayerTeamPacket.Parameters> parameters =
                packet.getParameters();

        if (parameters.isEmpty()) {
            return;
        }

        ClientboundSetPlayerTeamPacket.Parameters teamParameters =
                parameters.get();

        String rawText =
                teamParameters.playerPrefix().getString()
                        + teamParameters.playerSuffix().getString();

        String text = normalize(rawText);

        updateFloorFromText(text);
    }

    public static void updateFromScoreboard() {
        DungeonFloor detectedFloor = null;

        for (String line : SkyblockScoreboardData.getLines()) {
            Matcher matcher = FLOOR_PATTERN.matcher(normalize(line));

            if (matcher.find()) {
                detectedFloor = parseFloor(matcher.group(1));
                break;
            }
        }

        // The scoreboard is authoritative for the current area.
        // No Catacombs floor means the player is no longer in a run area.
        currentFloor = detectedFloor;
    }

    private static void updateFloorFromText(String text) {
        Matcher matcher = FLOOR_PATTERN.matcher(text);

        if (matcher.find()) {
            currentFloor = parseFloor(matcher.group(1));
        }
    }

    private static DungeonFloor parseFloor(String value) {
        try {
            return DungeonFloor.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static String normalize(String text) {
        if (text == null) {
            return "";
        }

        return FORMATTING.matcher(text)
                .replaceAll("")
                .replace('\u00A0', ' ')
                .trim();
    }

    public static DungeonFloor getCurrentFloor() {
        return currentFloor;
    }

    public static boolean hasCurrentFloor() {
        return currentFloor != null;
    }

    public static void clear() {
        currentFloor = null;
    }
}
