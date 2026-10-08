package io.github.scratchix.skyrat.client.core.skyblock;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

public final class SkyblockActionBarData {

    private static String lastRawActionBar = "";
    private static long lastUpdated = 0L;
    private static boolean initialized = false;

    private SkyblockActionBarData() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        ClientReceiveMessageEvents.MODIFY_GAME.register(
                (message, overlay) -> {
                    if (!overlay) {
                        return message;
                    }

                    update(message);
                    return message;
                }
        );

        initialized = true;
    }

    private static void update(Component message) {
        if (message == null) {
            return;
        }

        String raw = message.getString();

        if (raw.equals(lastRawActionBar)) {
            return;
        }

        lastRawActionBar = raw;
        lastUpdated = System.currentTimeMillis();

        SkyblockActionBarParser.ParseResult result =
                SkyblockActionBarParser.parse(raw);

        if (!result.hasAnyData()) {
            return;
        }

        if (result.getHealth() != null) {
            SkyblockActionBarParser.Resource health =
                    result.getHealth();

            SkyblockStats.setHealth(
                    health.current(),
                    health.max()
            );
        }

        if (result.getDefense() != null) {
            SkyblockStats.setDefense(
                    result.getDefense()
            );
        }

        if (result.getMana() != null) {
            SkyblockActionBarParser.Resource mana =
                    result.getMana();

            SkyblockStats.setMana(
                    mana.current(),
                    mana.max()
            );
        }

        if (result.getManaOverflow() != null) {
            SkyblockStats.setManaOverflow(
                    result.getManaOverflow()
            );
        }

        if (result.getVitality() != null) {
            SkyblockActionBarParser.Resource vitality =
                    result.getVitality();

            SkyblockStats.setVitality(
                    vitality.current(),
                    vitality.max()
            );
        }
    }

    public static String getLastRawActionBar() {
        return lastRawActionBar;
    }

    public static long getLastUpdated() {
        return lastUpdated;
    }
}
