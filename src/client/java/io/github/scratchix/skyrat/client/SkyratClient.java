package io.github.scratchix.skyrat.client;

import io.github.scratchix.skyrat.client.core.Core;
import io.github.scratchix.skyrat.client.feature.qol.LowFireHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class SkyratClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Core.initialize();
        LowFireHudRenderer.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    ClientCommandManager.literal("sr")
                            .executes(context -> {
                                MinecraftClientHolder.openSkyRatScreen();
                                return 1;
                            })
            );

            dispatcher.register(
                    ClientCommandManager.literal("skyrat")
                            .executes(context -> {
                                MinecraftClientHolder.openSkyRatScreen();
                                return 1;
                            })
            );
        });
    }
}
