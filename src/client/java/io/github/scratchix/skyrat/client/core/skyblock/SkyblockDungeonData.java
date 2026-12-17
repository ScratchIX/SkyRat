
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
            Pattern.compile("The Catacombs \\(([FM][1-7])\\)$");

    private static DungeonFloor currentFloor = null;

    private SkyblockDungeonData() {
    }

    public static void handleTeamPacket(
            ClientboundSetPlayerTeamPacket packet
    ) {
        if (packet == null || currentFloor != null) {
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

        String text = FORMATTING.matcher(rawText)
                .replaceAll("")
                .replace('\u00A0', ' ')
                .trim();

        Matcher matcher = FLOOR_PATTERN.matcher(text);

        if (!matcher.find()) {
            return;
        }

        try {
            currentFloor = DungeonFloor.valueOf(
                    matcher.group(1)
            );
        } catch (IllegalArgumentException ignored) {
            currentFloor = null;
        }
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
