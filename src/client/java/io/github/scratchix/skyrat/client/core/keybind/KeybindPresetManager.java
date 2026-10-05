package io.github.scratchix.skyrat.client.core.keybind;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;

import java.util.LinkedHashMap;
import java.util.Map;

public final class KeybindPresetManager {

    private static final Map<String, KeybindPreset> PRESETS =
            new LinkedHashMap<>();

    private static boolean initialized = false;

    private KeybindPresetManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        PRESETS.clear();
        PRESETS.putAll(ConfigManager.getPresets());

        if (!PRESETS.containsKey("Default")) {
            PRESETS.put(
                    "Default",
                    new KeybindPreset(
                            "Default",
                            ConfigManager.getKeybinds()
                    )
            );
        }

        syncToConfig();

        if (!PRESETS.containsKey(ConfigManager.getActivePreset())) {
            ConfigManager.setActivePreset("Default");
        }

        initialized = true;
    }

    public static KeybindPreset getPreset(String name) {
        if (name == null) {
            return null;
        }

        return PRESETS.get(name);
    }

    public static Map<String, KeybindPreset> getPresets() {
        return Map.copyOf(PRESETS);
    }

    public static String getActivePreset() {
        return ConfigManager.getActivePreset();
    }

    public static void saveCurrentAs(String name) {
        if (name == null || name.isBlank()) {
            return;
        }

        KeybindPreset preset = new KeybindPreset(
                name,
                KeybindManager.getCurrentKeybinds()
        );

        PRESETS.put(name, preset);
        syncToConfig();
        ConfigManager.setActivePreset(name);
    }

    public static boolean apply(String name) {
        KeybindPreset preset = getPreset(name);

        if (preset == null) {
            return false;
        }

        KeybindManager.applyKeybinds(preset.getKeybinds());
        ConfigManager.setActivePreset(name);
        return true;
    }

    public static boolean delete(String name) {
        if (name == null || name.equals("Default")) {
            return false;
        }

        if (PRESETS.remove(name) == null) {
            return false;
        }

        if (name.equals(ConfigManager.getActivePreset())) {
            ConfigManager.setActivePreset("Default");
        }

        syncToConfig();
        return true;
    }

    private static void syncToConfig() {
        ConfigManager.getPresets().clear();
        ConfigManager.getPresets().putAll(PRESETS);
        ConfigManager.save();
    }
}
