package io.github.scratchix.skyrat.client.core;

import io.github.scratchix.skyrat.client.core.command.CommandManager;
import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.keybind.KeybindManager;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import io.github.scratchix.skyrat.client.core.notification.Notifications;
import io.github.scratchix.skyrat.client.core.overlay.OverlayManager;
import io.github.scratchix.skyrat.client.core.skyblock.SkyblockDataManager;
import io.github.scratchix.skyrat.client.core.waypoint.WaypointManager;
import io.github.scratchix.skyrat.client.core.widget.WidgetManager;
import io.github.scratchix.skyrat.client.core.widget.WidgetOverlay;
import io.github.scratchix.skyrat.client.feature.general.StatsModule;
import io.github.scratchix.skyrat.client.feature.dungeons.timer.DungeonTimerModule;
import io.github.scratchix.skyrat.client.feature.dungeons.timer.DungeonTimerWidget;

public final class Core {

    private static boolean initialized = false;

    private Core() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        EventManager.initialize();
        ModuleManager.initialize();
        ConfigManager.initialize();
        Notifications.initialize();

        SkyblockDataManager.initialize();

        WidgetManager.initialize();
        OverlayManager.initialize();
        OverlayManager.register(new WidgetOverlay());

        StatsModule.registerWidgets();

        Module dungeonTimerModule =
                ModuleManager.getModule("Dungeon Timer");

        if (dungeonTimerModule instanceof DungeonTimerModule timerModule) {
            WidgetManager.register(
                    new DungeonTimerWidget(timerModule)
            );
        }

        WaypointManager.initialize();
        KeybindManager.initialize();
        CommandManager.initialize();

        initialized = true;
    }
}
