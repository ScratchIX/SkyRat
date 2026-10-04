package io.github.scratchix.skyrat.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import io.github.scratchix.skyrat.client.guiScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class SkyratClient implements ClientModInitializer {

    private static Screen screenToOpen = null;
    private static int screenTicks = 0;

    @Override
    public void onInitializeClient() {



        // end force close ticks
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (screenToOpen == null) return;

            screenTicks++;

            if (screenTicks < 5) return;

            client.setScreen(screenToOpen);

            screenToOpen = null;
            screenTicks = 0;
        });

        // COMMANDS
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            dispatcher.register(ClientCommandManager.literal("skyrat")
                    .executes(context -> {
                        MinecraftClient client = MinecraftClient.getInstance();

                        if (client.player != null) {
                            client.player.sendMessage(Text.literal("SkyRat is Running!"), false);
                        }

                        return 1;
                    })
            );

            dispatcher.register(ClientCommandManager.literal("gui")
                    .executes(context -> {
                        MinecraftClient client = MinecraftClient.getInstance();

                        if (client.player != null) {
                            client.player.sendMessage(Text.literal("Opening GUI..."), false);
                        }

                        /* screenToOpen = new Screen(Text.literal("Test")) {
                            @Override
                            public void render(DrawContext context, int mouseX, int mouseY, float delta) {
                                context.fill(0, 0, width, height, 0x8800FF00);
                                super.render(context, mouseX, mouseY, delta);
                            }
                        }; */

                        screenToOpen = new guiScreen();

                        return 1;
                    })
            );

        });

        // Startup Message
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
}