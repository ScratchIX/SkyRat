package io.github.scratchix.skyrat.client.core.keybind;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;

import java.util.LinkedHashMap;
import java.util.Map;

public final class KeybindPresetManager {

    private static final Map<String, KeybindPreset> PRESETS = new LinkedHashMap<>();
    private static boolean initialized = false;

    private KeybindPresetManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        PRESETS.putAll(ConfigManager.getPresets());

        if (!PRESETS.containsKey("Default")) {
            PRESETS.put("Default", new KeybindPreset(
                    "Default",
                    ConfigManager.getKeybinds()
            ));

            ConfigManager.getPresets().clear();
            ConfigManager.getPresets().putAll(PRESETS);
            ConfigManager.save();
        }

        initialized = true;
    }

    public static KeybindPreset getPreset(String name) {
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

        ConfigManager.getPresets().clear();
        ConfigManager.getPresets().putAll(PRESETS);
        ConfigManager.setActivePreset(name);
    }

    public static boolean apply(String name) {
        KeybindPreset preset = PRESETS.get(name);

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

        ConfigManager.getPresets().clear();
        ConfigManager.getPresets().putAll(PRESETS);
        ConfigManager.save();
        return true;
    }
}
