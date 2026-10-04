package io.github.scratchix.skyrat.client.core.module;

import io.github.scratchix.skyrat.client.feature.qol.LowFireModule;
import io.github.scratchix.skyrat.client.feature.qol.ToggleSprintModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Central registry for all SkyRat modules.
 */
public final class ModuleManager {

    private static final List<Module> MODULES = new ArrayList<>();
    private static boolean initialized = false;

    private ModuleManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        register(new LowFireModule());
        register(new ToggleSprintModule());

        initialized = true;
    }

    public static void register(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null.");
        }

        if (getModule(module.getName()) != null) {
            throw new IllegalArgumentException(
                    "A module named '" + module.getName() + "' is already registered."
            );
        }

        MODULES.add(module);
    }

    public static Module getModule(String name) {
        for (Module module : MODULES) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }

        return null;
    }

    public static List<Module> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> getModules(ModuleCategory category) {
        List<Module> result = new ArrayList<>();

        for (Module module : MODULES) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }

        return Collections.unmodifiableList(result);
    }

    public static void enableAll() {
        for (Module module : MODULES) {
            module.setEnabled(true);
        }
    }

    public static void disableAll() {
        for (Module module : MODULES) {
            module.setEnabled(false);
        }
    }
}
