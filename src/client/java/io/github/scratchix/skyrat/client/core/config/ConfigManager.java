package io.github.scratchix.skyrat.client.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.scratchix.skyrat.client.core.keybind.KeybindPreset;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ConfigManager {

    private static final int CONFIG_VERSION = 2;

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("skyrat")
            .resolve("config.json");

    private static final Path TEMP_CONFIG_PATH = CONFIG_PATH.resolveSibling(
            "config.json.tmp"
    );

    private static ConfigData data = new ConfigData();
    private static boolean initialized = false;
    private static boolean loading = false;

    private ConfigManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        load();
        initialized = true;
        save();
    }

    public static boolean isReady() {
        return initialized && !loading;
    }

    public static void save() {
        if (!initialized || loading) {
            return;
        }

        syncModuleStates();

        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(TEMP_CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }

            try {
                Files.move(
                        TEMP_CONFIG_PATH,
                        CONFIG_PATH,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(
                        TEMP_CONFIG_PATH,
                        CONFIG_PATH,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException exception) {
            System.err.println(
                    "[SkyRat] Failed to save config: " +
                    exception.getMessage()
            );
        }
    }

    public static Map<String, Boolean> getModuleStates() {
        return data.modules;
    }

    public static Map<String, Integer> getKeybinds() {
        return data.keybinds;
    }

    public static Map<String, KeybindPreset> getPresets() {
        return data.presets;
    }

    public static Map<String, WidgetPosition> getWidgetPositions() {
        return data.widgetPositions;
    }

    public static Map<String, Boolean> getStatVisibility() {
        return data.statVisibility;
    }

    public static void setStatEnabled(
            String id,
            boolean enabled
    ) {
        if (id == null || id.isBlank()) {
            return;
        }

        data.statVisibility.put(
                id,
                enabled
        );

        save();
    }

    public static String getActivePreset() {
        return data.activePreset;
    }

    public static void setActivePreset(String name) {
        if (name == null || name.isBlank()) {
            return;
        }

        data.activePreset = name;
        save();
    }

    public static void setKeybind(String id, int keyCode) {
        if (id == null) {
            return;
        }

        data.keybinds.put(id, keyCode);
        save();
    }

    public static void setWidgetPosition(
            String id,
            int x,
            int y
    ) {
        if (id == null || id.isBlank()) {
            return;
        }

        data.widgetPositions.put(
                id,
                new WidgetPosition(x, y)
        );

        save();
    }

    private static void syncModuleStates() {
        for (Module module : ModuleManager.getModules()) {
            data.modules.put(
                    module.getName(),
                    module.isEnabled()
            );
        }
    }

    private static void load() {
        loading = true;

        try {
            if (!Files.exists(CONFIG_PATH)) {
                return;
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ConfigData loaded = GSON.fromJson(reader, ConfigData.class);

                if (loaded == null) {
                    return;
                }

                if (loaded.modules != null) {
                    data.modules.putAll(loaded.modules);
                }

                if (loaded.keybinds != null) {
                    data.keybinds.putAll(loaded.keybinds);
                }

                if (loaded.presets != null) {
                    data.presets.putAll(loaded.presets);
                }

                if (loaded.widgetPositions != null) {
                    data.widgetPositions.putAll(loaded.widgetPositions);
                }

                if (loaded.statVisibility != null) {
                    data.statVisibility.putAll(
                            loaded.statVisibility
                    );
                }

                if (loaded.activePreset != null
                        && !loaded.activePreset.isBlank()) {
                    data.activePreset = loaded.activePreset;
                }

                data.version = CONFIG_VERSION;
            }

            for (Module module : ModuleManager.getModules()) {
                Boolean enabled = data.modules.get(module.getName());

                if (enabled != null) {
                    module.setEnabled(enabled);
                }
            }
        } catch (Exception exception) {
            System.err.println(
                    "[SkyRat] Failed to load config: " +
                    exception.getMessage()
            );
        } finally {
            loading = false;
        }
    }

    public static final class WidgetPosition {

        private final int x;
        private final int y;

        public WidgetPosition(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int x() {
            return x;
        }

        public int y() {
            return y;
        }
    }

    private static final class ConfigData {

        private int version = CONFIG_VERSION;
        private Map<String, Boolean> modules = new LinkedHashMap<>();
        private Map<String, Integer> keybinds = new LinkedHashMap<>();
        private Map<String, KeybindPreset> presets = new LinkedHashMap<>();
        private Map<String, WidgetPosition> widgetPositions =
                new LinkedHashMap<>();
        private Map<String, Boolean> statVisibility =
                new LinkedHashMap<>();
        private String activePreset = "Default";
    }
}