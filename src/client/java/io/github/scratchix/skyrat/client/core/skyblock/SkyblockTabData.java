package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.feature.general.StatsStat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.Collection;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SkyblockTabData {

    private static final Pattern PLAYERS_PATTERN =
            Pattern.compile("Players \\((\\d+)\\)");

    private static final Pattern AREA_PATTERN =
            Pattern.compile("(?m)^\\s*Area:\\s*(.+?)\\s*$");

    private static String lastTabText = "";
    private static long lastUpdated = 0L;
    private static int playerCount = 0;
    private static String currentArea = "";
    private static int parsedStatCount = 0;

    private SkyblockTabData() {
    }

    public static void update() {
        Minecraft client = Minecraft.getInstance();

        if (client.getConnection() == null) {
            return;
        }

        Collection<PlayerInfo> players =
                client.getConnection().getListedOnlinePlayers();

        StringBuilder builder = new StringBuilder();

        for (PlayerInfo player : players) {
            if (player.getTabListDisplayName() != null) {
                builder.append(
                        player.getTabListDisplayName().getString()
                );
            } else {
                builder.append(
                        player.getProfile().name()
                );
            }

            builder.append('\\n');
        }

        String text = builder.toString();

        if (text.equals(lastTabText)) {
            return;
        }

        lastTabText = text;
        lastUpdated = System.currentTimeMillis();

        Matcher playerMatcher =
                PLAYERS_PATTERN.matcher(text);

        playerCount =
                playerMatcher.find()
                        ? Integer.parseInt(playerMatcher.group(1))
                        : 0;

        Matcher areaMatcher =
                AREA_PATTERN.matcher(text);

        currentArea =
                areaMatcher.find()
                        ? areaMatcher.group(1).trim()
                        : "";

        Map<StatsStat, Double> stats =
                SkyblockTabParser.parse(text);

        SkyblockStats.clearTabValues();

        for (Map.Entry<StatsStat, Double> entry : stats.entrySet()) {
            StatsStat stat = entry.getKey();

            if (stat == StatsStat.HEALTH
                    || stat == StatsStat.MANA
                    || stat == StatsStat.VITALITY
                    || stat == StatsStat.DEFENSE) {
                continue;
            }

            SkyblockStats.setFromTab(
                    stat,
                    entry.getValue()
            );
        }

        parsedStatCount = stats.size();

        System.out.println(
                "[SkyRat] TAB UPDATE: entries="
                        + players.size()
                        + " stats="
                        + parsedStatCount
                        + " area="
                        + currentArea
        );

        for (Map.Entry<StatsStat, Double> entry : stats.entrySet()) {
            System.out.println(
                    "[SkyRat] TAB STAT: "
                            + entry.getKey().getDisplayName()
                            + "="
                            + entry.getValue()
            );
        }
    }

    public static String getLastTabText() {
        return lastTabText;
    }

    public static long getLastUpdated() {
        return lastUpdated;
    }

    public static int getPlayerCount() {
        return playerCount;
    }

    public static String getCurrentArea() {
        return currentArea;
    }

    public static int getParsedStatCount() {
        return parsedStatCount;
    }
}
