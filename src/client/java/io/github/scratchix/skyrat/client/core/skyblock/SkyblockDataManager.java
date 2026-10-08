package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.core.event.EventManager;
import net.minecraft.client.Minecraft;

public final class SkyblockDataManager {

    private static boolean initialized = false;

    private SkyblockDataManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        SkyblockActionBarData.initialize();

        EventManager.onClientTick(
                client -> SkyblockTabData.update()
        );

        initialized = true;
    }

    public static boolean isOnHypixel() {
        Minecraft client = Minecraft.getInstance();

        if (client.getCurrentServer() == null
                || client.getCurrentServer().ip == null) {
            return false;
        }

        String address =
                client.getCurrentServer().ip
                        .toLowerCase();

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
        return SkyblockStats.get(StatsStatBridge.DEFENSE);
    }

    private static final class StatsStatBridge {
        private static final io.github.scratchix.skyrat.client.feature.general.StatsStat DEFENSE =
                io.github.scratchix.skyrat.client.feature.general.StatsStat.DEFENSE;
    }
}
