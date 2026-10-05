package io.github.scratchix.skyrat.client;

import io.github.scratchix.skyrat.client.core.Core;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import io.github.scratchix.skyrat.client.core.notification.Notifications;
import io.github.scratchix.skyrat.client.core.widget.WidgetManager;
import io.github.scratchix.skyrat.client.feature.qol.LowFireHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class SkyratClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Core.initialize();
        LowFireHudRenderer.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && !client.player.isSpectator()) {
                // Reserved for future client-side startup reporting.
            }
        });

        Notifications.reportFeatureLoad(
                ModuleManager.getModuleCount(),
                ModuleManager.getInitializationFailures().toArray(new String[0])
        );

        WidgetManager.renderAll(
                net.minecraft.client.gui.DrawContext.class.cast(null),
                net.minecraft.client.render.RenderTickCounter.ZERO
        );
    }
}
