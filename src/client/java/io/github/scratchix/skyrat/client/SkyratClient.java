package io.github.scratchix.skyrat.client;

import io.github.scratchix.skyrat.client.core.Core;
import io.github.scratchix.skyrat.client.feature.qol.LowFireHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

public class SkyratClient implements ClientModInitializer {

    private static boolean openSkyRatScreen = false;

    @Override
    public void onInitializeClient() {
        Core.initialize();
        LowFireHudRenderer.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    ClientCommandManager.literal("sr")
                            .executes(context -> {
                                openSkyRatScreen = true;
                                return 1;
                            })
            );

            dispatcher.register(
                    ClientCommandManager.literal("skyrat")
                            .executes(context -> {
                                openSkyRatScreen = true;
                                return 1;
                            })
            );
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openSkyRatScreen) {
                openSkyRatScreen = false;
                client.setScreen(new SkyRatScreen());
            }
        });
    }
}
