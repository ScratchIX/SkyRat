
package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.feature.general.StatsStat;
import net.minecraft.client.Minecraft;

public final class SkyblockDataManager {

    private static boolean initialized = false;
    private static boolean wasConnected = false;

    private SkyblockDataManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        SkyblockActionBarData.initialize();
        SkyblockChatData.initialize();

        EventManager.onClientTick(client -> {
            boolean connected =
                    client.level != null
                            && client.player != null
                            && client.getConnection() != null;

            if (!connected) {
                SkyblockScoreboardData.clear();
                SkyblockBossBarData.clear();
                SkyblockDungeonData.clear();

                if (wasConnected) {
                    SkyblockChatData.clear();
                    SkyblockStats.clearAll();
                }

                wasConnected = false;
                return;
            }

            if (!isOnHypixel()) {
                SkyblockScoreboardData.clear();
                SkyblockBossBarData.clear();
                SkyblockDungeonData.clear();
                wasConnected = true;
                return;
            }

            wasConnected = true;

            SkyblockTabData.update();
            SkyblockScoreboardData.update();
            SkyblockBossBarData.update();

            // Update the floor after refreshing the scoreboard.
            // This also clears stale floor data when leaving a dungeon.
            SkyblockDungeonData.updateFromScoreboard();
        });

        initialized = true;
    }

    public static boolean isOnHypixel() {
        Minecraft client = Minecraft.getInstance();

        if (client.getCurrentServer() == null
                || client.getCurrentServer().ip == null) {
            return false;
        }

        String address =
                client.getCurrentServer().ip.toLowerCase();

        return address.equals("hypixel.net")
                || address.endsWith(".hypixel.net");
    }

    public static double getHealth() {
        return SkyblockStats.getHealth().current();
    }

    public static double getMaxHealth() {
        return SkyblockStats.getHealth().max();
    }

    public static double getMana() {
        return SkyblockStats.getMana().current();
    }

    public static double getMaxMana() {
        return SkyblockStats.getMana().max();
    }

    public static double getManaOverflow() {
        return SkyblockStats.getMana().extra();
    }

    public static double getVitality() {
        return SkyblockStats.getVitality().current();
    }

    public static double getMaxVitality() {
        return SkyblockStats.getVitality().max();
    }

    public static double getDefense() {
        return SkyblockStats.get(StatsStat.DEFENSE);
    }

    public static SkyblockScoreboardParser.Result getScoreboard() {
        return SkyblockScoreboardData.getParsed();
    }

    public static boolean hasScoreboard() {
        return SkyblockScoreboardData.hasData();
    }

    public static boolean hasBossBars() {
        return SkyblockBossBarData.hasData();
    }

    public static SkyblockChatParser.Result getLatestChatMessage() {
        return SkyblockChatData.getLatest();
    }
}
