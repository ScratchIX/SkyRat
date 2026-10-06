package io.github.scratchix.skyrat.client.core.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;

public final class EventManager {

    private static final SkyRatEvent<Minecraft> CLIENT_TICK =
            new SkyRatEvent<>();

    private static boolean initialized = false;

    private EventManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        ClientTickEvents.END_CLIENT_TICK.register(
                CLIENT_TICK::post
        );

        initialized = true;
    }

    public static void onClientTick(
            Consumer<Minecraft> listener
    ) {
        CLIENT_TICK.register(listener);
    }

    public static void removeClientTickListener(
            Consumer<Minecraft> listener
    ) {
        CLIENT_TICK.unregister(listener);
    }

    public static int getClientTickListenerCount() {
        return CLIENT_TICK.listenerCount();
    }
}