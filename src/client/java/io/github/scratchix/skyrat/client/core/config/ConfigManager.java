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
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central persistence system for SkyRat.
 *
 * Stores module enabled states, keybinds and keybind presets in:
 * config/skyrat/config.json
 */
public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("skyrat")
            .resolve("config.json");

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

        for (Module module : ModuleManager.getModules()) {
            data.modules.put(module.getName(), module.isEnabled());
        }

        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException exception) {
            System.err.println("[SkyRat] Failed to save config: " + exception.getMessage());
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

    public static String getActivePreset() {
        return data.activePreset;
    }

    public static void setActivePreset(String name) {
        data.activePreset = name;
        save();
    }

    public static void setKeybind(String id, int keyCode) {
        data.keybinds.put(id, keyCode);
        save();
    }

    private static void load() {
        loading = true;

        if (!Files.exists(CONFIG_PATH)) {
            loading = false;
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            ConfigData loaded = GSON.fromJson(reader, ConfigData.class);

            if (loaded != null) {
                if (loaded.modules != null) {
                    data.modules.putAll(loaded.modules);
                }

                if (loaded.keybinds != null) {
                    data.keybinds.putAll(loaded.keybinds);
                }

                if (loaded.presets != null) {
                    data.presets.putAll(loaded.presets);
                }

                if (loaded.activePreset != null && !loaded.activePreset.isBlank()) {
                    data.activePreset = loaded.activePreset;
                }
            }

            for (Module module : ModuleManager.getModules()) {
                Boolean enabled = data.modules.get(module.getName());

                if (enabled != null) {
                    module.setEnabled(enabled);
                }
            }
        } catch (Exception exception) {
            System.err.println("[SkyRat] Failed to load config: " + exception.getMessage());
        } finally {
            loading = false;
        }
    }

    private static final class ConfigData {
        private Map<String, Boolean> modules = new LinkedHashMap<>();
        private Map<String, Integer> keybinds = new LinkedHashMap<>();
        private Map<String, KeybindPreset> presets = new LinkedHashMap<>();
        private String activePreset = "Default";
    }
}
