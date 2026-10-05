package io.github.scratchix.skyrat.client.feature.general;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import net.minecraft.client.MinecraftClient;

import java.util.EnumMap;
import java.util.Map;

public final class StatsManager {

    private static final Map<StatsStat, Boolean> ENABLED_STATS =
            new EnumMap<>(StatsStat.class);

    private StatsManager() {
    }

    public static void initialize() {
        for (StatsStat stat : StatsStat.values()) {
            ENABLED_STATS.putIfAbsent(stat, true);
        }
    }

    public static boolean isEnabled(StatsStat stat) {
        return ENABLED_STATS.getOrDefault(stat, true);
    }

    public static void setEnabled(
            StatsStat stat,
            boolean enabled
    ) {
        if (stat == null) {
            return;
        }

        ENABLED_STATS.put(stat, enabled);

        if (ConfigManager.isReady()) {
            ConfigManager.setStatEnabled(
                    stat.name(),
                    enabled
            );
        }
    }

    public static void toggle(StatsStat stat) {
        setEnabled(stat, !isEnabled(stat));
    }

    public static void loadFromConfig() {
        Map<String, Boolean> saved =
                ConfigManager.getStatVisibility();

        for (StatsStat stat : StatsStat.values()) {
            Boolean enabled = saved.get(stat.name());

            if (enabled == null) {
                ENABLED_STATS.put(stat, true);
            } else {
                ENABLED_STATS.put(stat, enabled);
            }
        }
    }

    public static String getValue(StatsStat stat) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) {
            return "--";
        }

        return switch (stat) {
            case HEALTH ->
                    String.format(
                            "%.0f",
                            client.player.getHealth()
                    );

            case SPEED ->
                    getSpeed(client);

            default ->
                    "--";
        };
    }

    private static String getSpeed(MinecraftClient client) {
        if (client.player == null) {
            return "--";
        }

        /*
         * SkyBlock's Speed stat is not the same thing as
         * Minecraft's movement-speed attribute.
         *
         * Until the SkyBlock stat extraction layer is implemented,
         * do not display a misleading calculated value.
         */
        return "--";
    }
}