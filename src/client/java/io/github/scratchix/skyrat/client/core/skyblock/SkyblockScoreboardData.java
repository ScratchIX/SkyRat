
package io.github.scratchix.skyrat.client.core.skyblock;

import net.minecraft.client.Minecraft;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SkyblockScoreboardData {

    private static String title = "";
    private static List<String> rawLines = List.of();

    private static SkyblockScoreboardParser.Result parsed =
            SkyblockScoreboardParser.parse(List.of());

    private static long lastUpdated = 0L;

    private SkyblockScoreboardData() {
    }

    public static void update() {
        Minecraft client = Minecraft.getInstance();

        if (client.level == null || client.player == null) {
            clear();
            return;
        }

        Scoreboard scoreboard = client.level.getScoreboard();

        Objective objective = scoreboard.getDisplayObjective(
                DisplaySlot.SIDEBAR
        );

        if (objective == null) {
            clear();
            return;
        }

        String newTitle = objective.getDisplayName().getString();

        List<PlayerScoreEntry> entries = new ArrayList<>(
                scoreboard.listPlayerScores(objective)
        );

        entries.removeIf(entry ->
                entry.owner() == null
                        || entry.owner().startsWith("#")
        );

        entries.sort(
                Comparator.comparingInt(
                        PlayerScoreEntry::value
                ).reversed()
        );

        List<String> newLines = new ArrayList<>();

        for (PlayerScoreEntry entry : entries) {
            newLines.add(entry.owner());
        }

        if (newTitle.equals(title)
                && newLines.equals(rawLines)) {
            return;
        }

        title = newTitle;
        rawLines = List.copyOf(newLines);

        parsed = SkyblockScoreboardParser.parse(rawLines);
        lastUpdated = System.currentTimeMillis();
    }

    public static void clear() {
        if (title.isEmpty() && rawLines.isEmpty()) {
            return;
        }

        title = "";
        rawLines = List.of();

        parsed = SkyblockScoreboardParser.parse(List.of());
        lastUpdated = System.currentTimeMillis();
    }

    public static String getTitle() {
        return title;
    }

    public static List<String> getRawLines() {
        return rawLines;
    }

    public static List<String> getLines() {
        return parsed.lines();
    }

    public static String getValue(String key) {
        return parsed.get(key);
    }

    public static SkyblockScoreboardParser.Result getParsed() {
        return parsed;
    }

    public static boolean hasData() {
        return !rawLines.isEmpty();
    }

    public static long getLastUpdated() {
        return lastUpdated;
    }
}
