package io.github.scratchix.skyrat.client.core.notification;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.util.EnumMap;
import java.util.Map;

public final class Notifications {

    private static final Map<NotificationDestination, NotificationSink> SINKS =
            new EnumMap<>(NotificationDestination.class);

    private static final Map<NotificationLevel, Integer> COLORS =
            Map.of(
                    NotificationLevel.INFO, 0xFFB8B8C2,
                    NotificationLevel.SUCCESS, 0xFF63D48A,
                    NotificationLevel.WARNING, 0xFFE06B75
            );

    private static String[] failedFeatures = new String[0];

    private Notifications() {
    }

    public static void initialize() {
        if (SINKS.containsKey(NotificationDestination.CHAT)) {
            return;
        }

        SINKS.put(
                NotificationDestination.CHAT,
                (level, message) -> {
                    Minecraft client = Minecraft.getInstance();

                    if (client.player != null) {
                        client.player.sendSystemMessage(message);
                    }
                }
        );

        SINKS.put(
                NotificationDestination.ACTION_BAR,
                (level, message) -> {
                    Minecraft client = Minecraft.getInstance();

                    if (client.player != null) {
                        client.player.sendOverlayMessage(message);
                    }
                }
        );
    }

    public static void registerSink(
            NotificationDestination destination,
            NotificationSink sink
    ) {
        if (destination == null || sink == null) {
            throw new IllegalArgumentException("Notification destination and sink cannot be null.");
        }

        SINKS.put(destination, sink);
    }

    public static void info(String message) {
        send(NotificationLevel.INFO, message, NotificationDestination.CHAT);
    }

    public static void success(String message) {
        send(NotificationLevel.SUCCESS, message, NotificationDestination.CHAT);
    }

    public static void warning(String message) {
        send(NotificationLevel.WARNING, message, NotificationDestination.CHAT);
    }

    public static void send(
            NotificationLevel level,
            String message,
            NotificationDestination destination
    ) {
        initialize();

        NotificationSink sink = SINKS.get(destination);

        if (sink == null) {
            return;
        }

        sink.display(
                level,
                format(level, Component.literal(message))
        );
    }

    public static void setFailedFeatures(String[] features) {
        failedFeatures = features == null ? new String[0] : features.clone();
    }

    public static void reportFeatureLoad(
            int loaded,
            String[] failed
    ) {
        setFailedFeatures(failed);

        if (failedFeatures.length == 0) {
            success(loaded + " features loaded successfully.");
            return;
        }

        Component message = Component.literal(
                failedFeatures.length + " features failed to load. "
        ).append(
                Component.literal("[View failures]")
                        .withStyle(style -> style
                                .withColor(COLORS.get(NotificationLevel.WARNING))
                                .withUnderlined(true)
                                .withClickEvent(new ClickEvent.RunCommand("/sr failures"))
                                .withHoverEvent(new HoverEvent.ShowText(
                                        Component.literal("Click to view failed features.")
                                )))
        );

        initialize();

        NotificationSink sink = SINKS.get(NotificationDestination.CHAT);

        if (sink != null) {
            sink.display(
                    NotificationLevel.WARNING,
                    format(NotificationLevel.WARNING, message)
            );
        }
    }

    public static String[] getFailedFeatures() {
        return failedFeatures.clone();
    }

    public static MutableComponent createFailureListText() {
        if (failedFeatures.length == 0) {
            return Component.literal("No feature failures were recorded.");
        }

        MutableComponent result = Component.literal("SkyRat feature load failures:");

        for (String feature : failedFeatures) {
            result.append(
                    Component.literal("\n• " + feature)
                            .withStyle(style -> style.withColor(
                                    COLORS.get(NotificationLevel.WARNING)
                            ))
            );
        }

        return result;
    }

    private static Component format(
            NotificationLevel level,
            Component message
    ) {
        int color = COLORS.getOrDefault(
                level,
                COLORS.get(NotificationLevel.INFO)
        );

        return Component.literal("[SkyRat] ")
                .withStyle(style -> style.withColor(0xFF9B5CFF))
                .append(
                        message.copy().withStyle(
                                style -> style.withColor(color)
                        )
                );
    }
}