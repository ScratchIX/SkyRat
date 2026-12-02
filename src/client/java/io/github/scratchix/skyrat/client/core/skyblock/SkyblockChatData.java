
package io.github.scratchix.skyrat.client.core.skyblock;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class SkyblockChatData {

    private static final int MAX_HISTORY = 200;

    private static final Deque<SkyblockChatParser.Result> HISTORY =
            new ArrayDeque<>();

    private static final List<
            Consumer<SkyblockChatParser.Result>
            > LISTENERS = new CopyOnWriteArrayList<>();

    private static long lastUpdated = 0L;
    private static boolean initialized = false;

    private SkyblockChatData() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        ClientReceiveMessageEvents.GAME.register(
                (message, overlay) -> {
                    if (!overlay) {
                        receive(
                                message.getString(),
                                SkyblockChatParser.MessageType.SYSTEM
                        );
                    }
                }
        );

        ClientReceiveMessageEvents.CHAT.register(
                (message, signedMessage, sender,
                 params, receptionTimestamp) -> {

                    receive(
                            message.getString(),
                            SkyblockChatParser.MessageType.CHAT
                    );
                }
        );

        initialized = true;
    }

    private static void receive(
            String text,
            SkyblockChatParser.MessageType type
    ) {
        SkyblockChatParser.Result result =
                SkyblockChatParser.parse(text, type);

        if (!result.hasContent()) {
            return;
        }

        if (HISTORY.size() >= MAX_HISTORY) {
            HISTORY.removeFirst();
        }

        HISTORY.addLast(result);
        lastUpdated = result.receivedAt();

        for (Consumer<SkyblockChatParser.Result> listener
                : LISTENERS) {
            try {
                listener.accept(result);
            } catch (RuntimeException exception) {
                System.err.println(
                        "[SkyRat] Chat data listener failed: "
                                + exception.getMessage()
                );
            }
        }
    }

    public static void addListener(
            Consumer<SkyblockChatParser.Result> listener
    ) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removeListener(
            Consumer<SkyblockChatParser.Result> listener
    ) {
        LISTENERS.remove(listener);
    }

    public static List<SkyblockChatParser.Result>
    getHistory() {
        return List.copyOf(new ArrayList<>(HISTORY));
    }

    public static SkyblockChatParser.Result getLatest() {
        return HISTORY.peekLast();
    }

    public static void clear() {
        HISTORY.clear();
        lastUpdated = 0L;
    }

    public static long getLastUpdated() {
        return lastUpdated;
    }
}
//Privacy and lifecycle note:
// Chat history should be cleared on server disconnect or world/session changes.
// The data manager handles the basic disconnect case. This implementation does not write chat history to disk.