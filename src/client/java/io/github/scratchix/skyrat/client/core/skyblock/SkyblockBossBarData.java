
package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.mixin.BossHealthOverlayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SkyblockBossBarData {

    private static Map<UUID, SkyblockBossBarParser.Result> bars =
            Map.of();

    private static long lastUpdated = 0L;

    private SkyblockBossBarData() {
    }

    public static void update() {
        Minecraft client = Minecraft.getInstance();

        if (client.level == null || client.player == null) {
            clear();
            return;
        }

        BossHealthOverlay overlay =
                client.gui.hud.getBossOverlay();

        Map<UUID, LerpingBossEvent> active =
                ((BossHealthOverlayAccessor) overlay)
                        .skyrat$getEvents();

        Map<UUID, SkyblockBossBarParser.Result> next =
                new LinkedHashMap<>();

        for (Map.Entry<UUID, LerpingBossEvent> entry
                : active.entrySet()) {

            LerpingBossEvent event = entry.getValue();

            SkyblockBossBarParser.Result parsed =
                    SkyblockBossBarParser.parse(
                            entry.getKey(),
                            event.getName().getString(),
                            event.getProgress(),
                            event.getColor().name(),
                            event.getOverlay().name()
                    );

            next.put(entry.getKey(), parsed);
        }

        if (next.equals(bars)) {
            return;
        }

        bars = Collections.unmodifiableMap(next);
        lastUpdated = System.currentTimeMillis();
    }

    public static void clear() {
        if (bars.isEmpty()) {
            return;
        }

        bars = Map.of();
        lastUpdated = System.currentTimeMillis();
    }

    public static Map<UUID, SkyblockBossBarParser.Result>
    getAll() {
        return bars;
    }

    public static SkyblockBossBarParser.Result get(UUID id) {
        return bars.get(id);
    }

    public static List<SkyblockBossBarParser.Result>
    getActiveBars() {
        return List.copyOf(new ArrayList<>(bars.values()));
    }

    public static boolean hasData() {
        return !bars.isEmpty();
    }

    public static long getLastUpdated() {
        return lastUpdated;
    }
}
