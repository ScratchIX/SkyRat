package io.github.scratchix.skyrat.client.core.module;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;

public abstract class Module {

    private final String name;
    private final ModuleCategory category;
    private final boolean hasKeybind;
    private final int defaultKeybind;

    private boolean enabled;

    protected Module(String name, ModuleCategory category) {
        this(name, category, false, -1);
    }

    protected Module(
            String name,
            ModuleCategory category,
            boolean hasKeybind
    ) {
        this(name, category, hasKeybind, -1);
    }

    protected Module(
            String name,
            ModuleCategory category,
            boolean hasKeybind,
            int defaultKeybind
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Module name cannot be blank.");
        }

        if (category == null) {
            throw new IllegalArgumentException("Module category cannot be null.");
        }

        this.name = name;
        this.category = category;
        this.hasKeybind = hasKeybind;
        this.defaultKeybind = defaultKeybind;
    }

    public final String getName() {
        return name;
    }

    public final ModuleCategory getCategory() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final boolean hasKeybind() {
        return hasKeybind;
    }

    public final int getDefaultKeybind() {
        return defaultKeybind;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }

        boolean previous = this.enabled;
        this.enabled = enabled;

        try {
            if (enabled) {
                onEnable();
            } else {
                onDisable();
            }
        } catch (Throwable throwable) {
            this.enabled = previous;

            System.err.println(
                    "[SkyRat] Module '" + name +
                    "' failed to " + (enabled ? "enable" : "disable") +
                    ": " + throwable.getMessage()
            );

            throwable.printStackTrace();
            return;
        }

        if (ConfigManager.isReady()) {
            ConfigManager.save();
        }
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }
}
