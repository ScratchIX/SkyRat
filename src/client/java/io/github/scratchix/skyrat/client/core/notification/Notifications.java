package io.github.scratchix.skyrat.client.core.notification;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;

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
                    MinecraftClient client = MinecraftClient.getInstance();

                    if (client.player != null) {
                        client.player.sendMessage(message, false);
                    }
                }
        );

        SINKS.put(
                NotificationDestination.ACTION_BAR,
                (level, message) -> {
                    MinecraftClient client = MinecraftClient.getInstance();

                    if (client.player != null) {
                        client.player.sendMessage(message, true);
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
                format(level, Text.literal(message))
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

        Text message = Text.literal(
                failedFeatures.length + " features failed to load. "
        ).append(
                Text.literal("[View failures]")
                        .styled(style -> style
                                .withColor(COLORS.get(NotificationLevel.WARNING))
                                .withUnderline(true)
                                .withClickEvent(new ClickEvent.RunCommand("/sr failures"))
                                .withHoverEvent(new HoverEvent.ShowText(
                                        Text.literal("Click to view failed features.")
                                )))
        );

        initialize();

        NotificationSink sink = SINKS.get(NotificationDestination.CHAT);

        if (sink != null) {
            sink.display(NotificationLevel.WARNING, format(
                    NotificationLevel.WARNING,
                    message
            ));
        }
    }

    public static String[] getFailedFeatures() {
        return failedFeatures.clone();
    }

    public static Text createFailureListText() {
        if (failedFeatures.length == 0) {
            return Text.literal("No feature failures were recorded.");
        }

        Text result = Text.literal("SkyRat feature load failures:");

        for (String feature : failedFeatures) {
            result.append(
                    Text.literal("\n• " + feature)
                            .styled(style -> style.withColor(
                                    COLORS.get(NotificationLevel.WARNING)
                            ))
            );
        }

        return result;
    }

    private static Text format(NotificationLevel level, Text message) {
        int color = COLORS.getOrDefault(level, COLORS.get(NotificationLevel.INFO));

        return Text.literal("[SkyRat] ")
                .styled(style -> style.withColor(0xFF9B5CFF))
                .append(
                        message.copy().styled(style -> style.withColor(color))
                );
    }
}
