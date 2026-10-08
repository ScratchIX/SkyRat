package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.feature.general.StatsStat;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class SkyblockStats {

    private static final Map<StatsStat, Double> VALUES =
            new EnumMap<>(StatsStat.class);

    private static final Map<StatsStat, Boolean> AVAILABLE =
            new EnumMap<>(StatsStat.class);

    private static final Map<StatsStat, Double> TAB_VALUES =
            new EnumMap<>(StatsStat.class);

    private static Resource health =
            new Resource(0, 0, 0);

    private static Resource mana =
            new Resource(0, 0, 0);

    private static Resource vitality =
            new Resource(0, 0, 0);

    private static long lastUpdated = 0L;

    private SkyblockStats() {
    }

    public static void set(StatsStat stat, double value) {
        if (stat == null) {
            return;
        }

        VALUES.put(stat, value);
        AVAILABLE.put(stat, true);
        lastUpdated = System.currentTimeMillis();
    }

    public static void setFromTab(
            StatsStat stat,
            double value
    ) {
        if (stat == null) {
            return;
        }

        TAB_VALUES.put(stat, value);
        VALUES.put(stat, value);
        AVAILABLE.put(stat, true);
        lastUpdated = System.currentTimeMillis();
    }

    public static double get(StatsStat stat) {
        if (stat == null) {
            return 0;
        }

        return VALUES.getOrDefault(stat, 0D);
    }

    public static boolean hasValue(StatsStat stat) {
        return stat != null && AVAILABLE.getOrDefault(stat, false);
    }

    public static boolean hasData() {
        return !VALUES.isEmpty()
                || health.max() > 0
                || mana.max() > 0
                || vitality.max() > 0;
    }

    public static Map<StatsStat, Double> getAll() {
        return Collections.unmodifiableMap(VALUES);
    }

    public static Map<StatsStat, Double> getTabValues() {
        return Collections.unmodifiableMap(TAB_VALUES);
    }

    public static Resource getHealth() {
        return health;
    }

    public static Resource getMana() {
        return mana;
    }

    public static Resource getVitality() {
        return vitality;
    }

    public static void setHealth(int current, int max) {
        health = new Resource(current, max, 0);
        set(StatsStat.HEALTH, current);
    }

    public static void setMana(int current, int max) {
        mana = new Resource(
                current,
                max,
                mana.extra()
        );
        set(StatsStat.MANA, current);
    }

    public static void setManaOverflow(int overflow) {
        mana = new Resource(
                mana.current(),
                mana.max(),
                overflow
        );
        set(StatsStat.MANA, mana.current());
    }

    public static void setVitality(int current, int max) {
        vitality = new Resource(current, max, 0);
        set(StatsStat.VITALITY, current);
    }

    public static void setDefense(int value) {
        set(StatsStat.DEFENSE, value);
    }

    public static void clearTabValues() {
        for (StatsStat stat : TAB_VALUES.keySet()) {
            VALUES.remove(stat);
            AVAILABLE.remove(stat);
        }

        TAB_VALUES.clear();
    }

    public static void clearAll() {
        VALUES.clear();
        AVAILABLE.clear();
        TAB_VALUES.clear();

        health = new Resource(0, 0, 0);
        mana = new Resource(0, 0, 0);
        vitality = new Resource(0, 0, 0);
        lastUpdated = 0L;
    }

    public static long getLastUpdated() {
        return lastUpdated;
    }

    public record Resource(
            int current,
            int max,
            int extra
    ) {
    }
}
