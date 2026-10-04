package io.github.scratchix.skyrat.client.core.module;

import io.github.scratchix.skyrat.client.core.config.ConfigManager;

/**
 * Base class for every SkyRat feature/module.
 */
public abstract class Module {

    private final String name;
    private final ModuleCategory category;
    private boolean enabled;

    protected Module(String name, ModuleCategory category) {
        this.name = name;
        this.category = category;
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

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }

        this.enabled = enabled;

        if (enabled) {
            onEnable();
        } else {
            onDisable();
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
