package io.github.scratchix.skyrat.client.core.keybind;

/**
 * Central entry point for SkyRat keybind registration.
 */
public final class KeybindManager {

    private static boolean initialized = false;

    private KeybindManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        // Keybind registration will be implemented here.
        initialized = true;
    }
}
