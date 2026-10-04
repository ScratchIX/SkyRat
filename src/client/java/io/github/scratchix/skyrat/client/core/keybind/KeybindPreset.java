package io.github.scratchix.skyrat.client.core.keybind;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A named collection of SkyRat keybinds.
 */
public class KeybindPreset {

    private String name;
    private Map<String, Integer> keybinds = new LinkedHashMap<>();

    public KeybindPreset() {
        this("Default");
    }

    public KeybindPreset(String name) {
        this.name = name;
    }

    public KeybindPreset(String name, Map<String, Integer> keybinds) {
        this.name = name;
        if (keybinds != null) {
            this.keybinds.putAll(keybinds);
        }
    }

    public String getName() {
        return name;
    }

    public Map<String, Integer> getKeybinds() {
        return keybinds;
    }
}
