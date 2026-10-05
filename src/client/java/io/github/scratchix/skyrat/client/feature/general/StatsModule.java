package io.github.scratchix.skyrat.client.feature.general;

import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleCategory;
import io.github.scratchix.skyrat.client.core.widget.WidgetManager;

public final class StatsModule extends Module {

    private static StatsModule instance;

    public StatsModule() {
        super(
                "Stats",
                ModuleCategory.GENERAL
        );

        instance = this;
    }

    public static StatsModule getInstance() {
        return instance;
    }

    @Override
    protected void onEnable() {
        StatsManager.initialize();
        StatsManager.loadFromConfig();
    }

    @Override
    protected void onDisable() {
        // Widgets remain registered and retain
        // their saved positions.
    }

    public static void registerWidgets() {
        StatsManager.initialize();
        StatsManager.loadFromConfig();

        for (StatsStat stat : StatsStat.values()) {
            WidgetManager.register(
                    new StatsWidget(stat)
            );
        }
    }
}