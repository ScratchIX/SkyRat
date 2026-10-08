package io.github.scratchix.skyrat.client.feature.general;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockStats;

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

    public static void setEnabled(StatsStat stat, boolean enabled) {
        if (stat == null) {
            return;
        }

        ENABLED_STATS.put(stat, enabled);

        if (ConfigManager.isReady()) {
            ConfigManager.setStatEnabled(stat.name(), enabled);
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

            ENABLED_STATS.put(
                    stat,
                    enabled == null ? true : enabled
            );
        }
    }

    public static double getNumericValue(StatsStat stat) {
        return SkyblockStats.get(stat);
    }

    public static boolean hasValue(StatsStat stat) {
        return SkyblockStats.hasValue(stat);
    }

    public static String getValue(StatsStat stat) {
        if (stat == null || !SkyblockStats.hasData()) {
            return "--";
        }

        return switch (stat) {
            case HEALTH -> {
                SkyblockStats.Resource health =
                        SkyblockStats.getHealth();

                if (health.max() <= 0) {
                    yield "--";
                }

                yield health.current() + "/" + health.max();
            }

            case MANA -> {
                SkyblockStats.Resource mana =
                        SkyblockStats.getMana();

                if (mana.max() <= 0) {
                    yield "--";
                }

                if (mana.extra() > 0) {
                    yield mana.current()
                            + "/"
                            + mana.max()
                            + " +"
                            + mana.extra();
                }

                yield mana.current() + "/" + mana.max();
            }

            case VITALITY -> {
                SkyblockStats.Resource vitality =
                        SkyblockStats.getVitality();

                if (vitality.max() <= 0) {
                    yield "--";
                }

                yield vitality.current()
                        + "/"
                        + vitality.max();
            }

            case DEFENSE ->
                    formatNumber(SkyblockStats.get(stat));

            default -> {
                if (!SkyblockStats.hasValue(stat)) {
                    yield "--";
                }

                double value = SkyblockStats.get(stat);

                if (value == 0) {
                    yield "--";
                }

                yield formatNumber(value);
            }
        };
    }

    private static String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.format("%.0f", value);
        }

        return String.format("%.2f", value);
    }
}
