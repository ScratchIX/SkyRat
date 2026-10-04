package io.github.scratchix.skyrat.client.core.event;

/**
 * Central entry point for SkyRat's internal event framework.
 *
 * Fabric events can be registered directly by modules for now. This manager
 * provides a dedicated place for SkyRat-specific event infrastructure later.
 */
public final class EventManager {

    private static boolean initialized = false;

    private EventManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        // SkyRat-specific event infrastructure will be initialized here.
        initialized = true;
    }
}
