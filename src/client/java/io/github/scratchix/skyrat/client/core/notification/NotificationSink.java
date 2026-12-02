package io.github.scratchix.skyrat.client.core.notification;

import net.minecraft.network.chat.Component;

@FunctionalInterface
public interface NotificationSink {

    void display(NotificationLevel level, Component message);
}
