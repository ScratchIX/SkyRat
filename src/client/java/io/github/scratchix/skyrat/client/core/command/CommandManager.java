package io.github.scratchix.skyrat.client.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.scratchix.skyrat.client.SkyRatScreen;
import io.github.scratchix.skyrat.client.core.notification.Notifications;
import io.github.scratchix.skyrat.client.core.widget.WidgetEditorScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class CommandManager {

    private static final String[] CATEGORY_NAMES = {
            "general", "dungeons", "mining", "farming",
            "fishing", "combat", "qol"
    };

    private static boolean initialized = false;

    private CommandManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> registerCommands(dispatcher)
        );

        initialized = true;
    }

    private static void registerCommands(
            CommandDispatcher<FabricClientCommandSource> dispatcher
    ) {
        LiteralArgumentBuilder<FabricClientCommandSource> sr =
                ClientCommandManager.literal("sr")
                        .executes(context -> {
                            openGui(0);
                            return 1;
                        });

        sr.then(ClientCommandManager.literal("gui")
                .executes(context -> {
                    openGui(0);
                    return 1;
                }));

        sr.then(ClientCommandManager.literal("help")
                .executes(context -> {
                    sendHelp();
                    return 1;
                }));

        sr.then(ClientCommandManager.literal("update")
                .executes(context -> {
                    showUpdateNotice();
                    return 1;
                }));

        sr.then(ClientCommandManager.literal("srgui")
                .executes(context -> {
                    openWidgetEditor();
                    return 1;
                }));

        sr.then(ClientCommandManager.literal("failures")
                .executes(context -> {
                    showFailures();
                    return 1;
                }));

        for (int i = 0; i < CATEGORY_NAMES.length; i++) {
            final int categoryIndex = i + 1;

            sr.then(ClientCommandManager.literal(CATEGORY_NAMES[i])
                    .executes(context -> {
                        openGui(categoryIndex);
                        return 1;
                    }));
        }

        dispatcher.register(sr);

        LiteralArgumentBuilder<FabricClientCommandSource> skyrat =
                ClientCommandManager.literal("skyrat")
                        .executes(context -> {
                            openGui(0);
                            return 1;
                        });

        skyrat.then(ClientCommandManager.literal("gui")
                .executes(context -> {
                    openGui(0);
                    return 1;
                }));

        skyrat.then(ClientCommandManager.literal("help")
                .executes(context -> {
                    sendHelp();
                    return 1;
                }));

        dispatcher.register(skyrat);

        registerAlias(dispatcher, "srgui", CommandManager::openWidgetEditor);
        registerAlias(dispatcher, "srhelp", CommandManager::sendHelp);
        registerAlias(dispatcher, "srupdate", CommandManager::showUpdateNotice);
        registerAlias(dispatcher, "srfailures", CommandManager::showFailures);

        for (int i = 0; i < CATEGORY_NAMES.length; i++) {
            final int categoryIndex = i + 1;

            registerAlias(
                    dispatcher,
                    "sr" + CATEGORY_NAMES[i],
                    () -> openGui(categoryIndex)
            );
        }
    }

    private static void registerAlias(
            CommandDispatcher<FabricClientCommandSource> dispatcher,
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

        client.player.sendMessage(
                Text.literal("[SkyRat] Commands:")
                        .append(Text.literal("\n/sr or /skyrat - Open the SkyRat GUI"))
                        .append(Text.literal("\n/sr gui - Open the SkyRat GUI"))
                        .append(Text.literal("\n/sr <category> - Open a module category"))
                        .append(Text.literal("\n/srgui - Open the widget editor"))
                        .append(Text.literal("\n/srhelp - Show this help"))
                        .append(Text.literal("\n/srupdate - Open the future update page"))
        );
    }

    private static void showFailures() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null) {
            client.player.sendMessage(
                    Notifications.createFailureListText()
            );
        }
    }

    private static void showUpdateNotice() {
        Notifications.info("The SkyRat update site is not available yet.");
    }
}
