package io.github.scratchix.skyrat.client.core.chat;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class ChatMessageHistory {

    private static final long TIMEOUT_MS = 60_000L;
    private static final long DIVIDER_TIMEOUT_MS = 5_000L;

    private final Map<Integer, CompactMessage> messages =
            new HashMap<>(256);

    private List<CompactMessage> currentDividerSet;

    public CompactMessage compact(Component component) {
        int hash = component.hashCode();

        CompactMessage message = messages.get(hash);

        if (message == null || message.isOld()) {
            message = new CompactMessage(component);

            if (!message.isDivider()) {
                messages.put(hash, message);
            }
        }

        processDivider(message);
        message.increment();

        if (message.shouldCompact()) {
            message.remove();
        }

        return message;
    }

    public void prune() {
        removeIf(CompactMessage::isOld);
    }

    public void clear() {
        messages.clear();
        currentDividerSet = null;
    }

    private void removeIf(Predicate<CompactMessage> predicate) {
        messages.values().removeIf(predicate);
    }

    private void processDivider(CompactMessage message) {
        if (currentDividerSet != null) {
            CompactMessage first = currentDividerSet.get(0);

            if (System.currentTimeMillis() - first.getLastSeen()
                    > DIVIDER_TIMEOUT_MS) {
                currentDividerSet = null;
            }
        }

        if (message.isDivider()) {
            if (currentDividerSet == null) {
                currentDividerSet = new ArrayList<>();
            } else {
                associateDividers(message);
                currentDividerSet = null;
            }
        }

        if (currentDividerSet != null) {
            currentDividerSet.add(message);
        }
    }

    private void associateDividers(CompactMessage lastDivider) {
        if (currentDividerSet == null || currentDividerSet.size() < 2) {
            return;
        }

        currentDividerSet.get(1).addDivider(currentDividerSet.get(0));
        currentDividerSet.get(currentDividerSet.size() - 1)
                .addDivider(lastDivider);
    }
}
