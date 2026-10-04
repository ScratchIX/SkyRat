package io.github.scratchix.skyrat.client.core;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;
import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.keybind.KeybindManager;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;

/**
 * Entry point for SkyRat's client-side core systems.
 *
 * This keeps initialization of the framework in one place so
 * SkyratClient does not need to know about individual core managers.
 */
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
        KeybindManager.initialize();

        initialized = true;
    }
}
