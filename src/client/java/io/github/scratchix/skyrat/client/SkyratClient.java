package io.github.scratchix.skyrat.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class SkyratClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Client commands
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("sr")
                    .executes(context -> openSkyRatGui()));

            dispatcher.register(ClientCommandManager.literal("skyrat")
                    .executes(context -> openSkyRatGui()));
        });

        // Startup message
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                client.player.sendMessage(
                        Text.literal("SkyRat Initialized")
                                .formatted(Formatting.BOLD, Formatting.DARK_PURPLE),
                        false
                );
            }
        });
    }

    private static int openSkyRatGui() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen == null) {
            client.setScreen(new SkyRatScreen());
        } else {
            client.setScreen(new SkyRatScreen());
        }

        return 1;
    }
}
