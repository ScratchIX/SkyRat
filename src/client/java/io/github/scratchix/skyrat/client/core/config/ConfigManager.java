package io.github.scratchix.skyrat.client.core.config;

/**
 * Central entry point for SkyRat configuration.
 *
 * Persistence and individual setting types will be added here as the
 * configuration system is implemented.
 */
public final class ConfigManager {

    private static boolean initialized = false;

    private ConfigManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        // Configuration loading will be implemented here.
        initialized = true;
    }
}
