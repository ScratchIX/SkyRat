package io.github.scratchix.skyrat.client.core.module;

import io.github.scratchix.skyrat.client.feature.qol.NoFireModule;
import io.github.scratchix.skyrat.client.feature.qol.ToggleSprintModule;
import io.github.scratchix.skyrat.client.feature.general.StatsModule;
import io.github.scratchix.skyrat.client.feature.qol.NoChatSpamModule;
import io.github.scratchix.skyrat.client.feature.dungeons.AutoGGModule;
import io.github.scratchix.skyrat.client.feature.dungeons.timer.DungeonTimerModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class ModuleManager {

    private static final List<Module> MODULES = new ArrayList<>();
    private static final List<String> INITIALIZATION_FAILURES = new ArrayList<>();

    private static boolean initialized = false;

    private ModuleManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        registerSafely("No Fire", NoFireModule::new);
        registerSafely("No Chat Spam", NoChatSpamModule::new);
        registerSafely("Toggle Sprint", ToggleSprintModule::new);
        registerSafely("Stats", StatsModule::new);
        registerSafely("Auto GG", AutoGGModule::new);
        registerSafely("Dungeon Timer", DungeonTimerModule::new);

        initialized = true;
    }

    private static void registerSafely(
            String expectedName,
            Supplier<Module> factory
    ) {
        try {
            Module module = factory.get();
            register(module);
        } catch (Throwable throwable) {
            INITIALIZATION_FAILURES.add(expectedName);
            System.err.println(
                    "[SkyRat] Failed to initialize module '" +
                            expectedName + "': " + throwable.getMessage()
            );
            throwable.printStackTrace();
        }
    }

    public static void register(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null.");
        }

        if (getModule(module.getName()) != null) {
            throw new IllegalArgumentException(
                    "A module named '" + module.getName() +
                            "' is already registered."
            );
        }

        MODULES.add(module);
    }

    public static Module getModule(String name) {
        if (name == null) {
            return null;
        }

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

    public static int getModuleCount() {
        return MODULES.size();
    }

    public static List<String> getInitializationFailures() {
        return Collections.unmodifiableList(INITIALIZATION_FAILURES);
    }
}
