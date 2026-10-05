package io.github.scratchix.skyrat.client.core;

import io.github.scratchix.skyrat.client.core.command.CommandManager;
import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.keybind.KeybindManager;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import io.github.scratchix.skyrat.client.core.notification.Notifications;
import io.github.scratchix.skyrat.client.core.overlay.OverlayManager;
import io.github.scratchix.skyrat.client.core.waypoint.WaypointManager;
import io.github.scratchix.skyrat.client.core.widget.WidgetManager;

public final class Core {

    private static boolean initialized = false;

    private Core() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        ModuleManager.initialize();
        ConfigManager.initialize();
        EventManager.initialize();
        Notifications.initialize();
        OverlayManager.initialize();
        WidgetManager.initialize();
        WaypointManager.initialize();
        KeybindManager.initialize();
        CommandManager.initialize();

        initialized = true;
    }
}
