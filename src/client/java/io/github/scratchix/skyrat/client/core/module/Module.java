package io.github.scratchix.skyrat.client.core.module;

/**
 * Base class for every SkyRat feature/module.
 *
 * A module owns its identity and enabled state. Individual features
 * should extend this class and override onEnable/onDisable when needed.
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
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    /**
     * Called when this module is enabled.
     */
    protected void onEnable() {
    }

    /**
     * Called when this module is disabled.
     */
    protected void onDisable() {
    }
}
