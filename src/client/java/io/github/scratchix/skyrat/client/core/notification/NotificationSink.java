package io.github.scratchix.skyrat.client.core.notification;

import net.minecraft.text.Text;

@FunctionalInterface
public interface NotificationSink {

    void display(NotificationLevel level, Text message);
}
