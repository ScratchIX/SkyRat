package io.github.scratchix.skyrat.client;

import io.github.scratchix.skyrat.client.core.Core;
import io.github.scratchix.skyrat.client.core.event.EventManager;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import io.github.scratchix.skyrat.client.core.notification.Notifications;
import net.fabricmc.api.ClientModInitializer;

public class SkyratClient implements ClientModInitializer {

    private boolean startupReported = false;

    @Override
    public void onInitializeClient() {
        Core.initialize();

        EventManager.onClientTick(client -> {
            if (startupReported || client.player == null) {
                return;
            }

            startupReported = true;

            Notifications.reportFeatureLoad(
                    ModuleManager.getModuleCount(),
                    ModuleManager.getInitializationFailures()
                            .toArray(new String[0])
            );
        });
    }
}