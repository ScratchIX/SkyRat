package io.github.scratchix.skyrat.client.core.command;

import io.github.scratchix.skyrat.client.SkyRatScreen;
import io.github.scratchix.skyrat.client.core.notification.Notifications;
import io.github.scratchix.skyrat.client.core.widget.WidgetEditorScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class CommandManager {

    private static final String[] CATEGORY_NAMES = {
            "general",
            "dungeons",
            "mining",
            "farming",
            "fishing",
            "combat",
            "qol"
    };

    private CommandManager() {
    }

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> {
                    dispatcher.register(
                            ClientCommandManager.literal("sr")
                                    .executes(context -> {
                                        openGui(0);
                                        return 1;
                                    })
                                    .then(ClientCommandManager.literal("gui")
                                            .executes(context -> {
                                                openGui(0);
                                                return 1;
                                            }))
                                    .then(ClientCommandManager.literal("help")
                                            .executes(context -> {
                                                sendHelp();
                                                return 1;
                                            }))
                                    .then(ClientCommandManager.literal("update")
                                            .executes(context -> {
                                                Notifications.info(
                                                        "The SkyRat update site is not available yet."
                                                );
                                                return 1;
                                            }))
                                    .then(ClientCommandManager.literal("srgui")
                                            .executes(context -> {
                                                openWidgetEditor();
                                                return 1;
                                            }))
                                    .then(ClientCommandManager.literal("failures")
                                            .executes(context -> {
                                                MinecraftClient client =
                                                        MinecraftClient.getInstance();

                                                if (client.player != null) {
                                                    client.player.sendMessage(
                                                            Notifications.createFailureListText()
                                                    );
                                                }

                                                return 1;
                                            }))
                                    .then(categoryCommands());

                    dispatcher.register(
                            ClientCommandManager.literal("skyrat")
                                    .executes(context -> {
                                        openGui(0);
                                        return 1;
                                    })
                                    .then(ClientCommandManager.literal("gui")
                                            .executes(context -> {
                                                openGui(0);
                                                return 1;
                                            }))
                                    .then(ClientCommandManager.literal("help")
                                            .executes(context -> {
                                                sendHelp();
                                                return 1;
                                            }))
                    );

                    registerAlias(dispatcher, "srgui", CommandManager::openWidgetEditor);
                    registerAlias(dispatcher, "srhelp", CommandManager::sendHelp);
                    registerAlias(dispatcher, "srupdate", CommandManager::showUpdateNotice);

                    for (int i = 0; i < CATEGORY_NAMES.length; i++) {
                        final int categoryIndex = i + 1;
                        registerAlias(
                                dispatcher,
                                "sr" + CATEGORY_NAMES[i],
                                () -> openGui(categoryIndex)
                        );
                    }
                }
        );
    }

    private static net.minecraft.command.CommandNode<?> categoryCommands() {
        return ClientCommandManager.literal("general")
                .executes(context -> {
                    openGui(1);
                    return 1;
                })
                .then(ClientCommandManager.literal("dungeons")
                        .executes(context -> {
                            openGui(2);
                            return 1;
                        }))
                .then(ClientCommandManager.literal("mining")
                        .executes(context -> {
                            openGui(3);
                            return 1;
                        }))
                .then(ClientCommandManager.literal("farming")
                        .executes(context -> {
                            openGui(4);
                            return 1;
                        }))
                .then(ClientCommandManager.literal("fishing")
                        .executes(context -> {
                            openGui(5);
                            return 1;
                        }))
                .then(ClientCommandManager.literal("combat")
                        .executes(context -> {
                            openGui(6);
                            return 1;
                        }))
                .then(ClientCommandManager.literal("qol")
                        .executes(context -> {
                            openGui(7);
                            return 1;
                        }));
    }

    private static void registerAlias(
            com.mojang.brigadier.CommandDispatcher<?> dispatcher,
            String name,
            Runnable action
    ) {
        dispatcher.register(
                ClientCommandManager.literal(name)
                        .executes(context -> {
                            action.run();
                            return 1;
                        })
        );
    }

    private static void openGui(int categoryIndex) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen == null) {
            client.setScreen(new SkyRatScreen(categoryIndex));
        }
    }

    private static void openWidgetEditor() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.currentScreen == null) {
            client.setScreen(new WidgetEditorScreen());
        }
    }

    private static void sendHelp() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) {
            return;
        }

        client.player.sendMessage(Text.literal(
                "[SkyRat] Commands: /sr, /sr gui, /sr help, /sr update, /sr srgui, "
                        + "/sr general, /sr dungeons, /sr mining, /sr farming, "
                        + "/sr fishing, /sr combat, /sr qol"
        ));
    }

    private static void showUpdateNotice() {
        Notifications.info("The SkyRat update site is not available yet.");
    }
}
