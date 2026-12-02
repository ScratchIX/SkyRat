
package io.github.scratchix.skyrat.client.core.skyblock;

import java.util.regex.Pattern;

public final class SkyblockChatParser {

    private static final Pattern FORMATTING =
            Pattern.compile("(?i)§[0-9a-fk-or]");

    private SkyblockChatParser() {
    }

    public enum MessageType {
        CHAT,
        SYSTEM
    }

    public static Result parse(
            String raw,
            MessageType type
    ) {
        String original = raw == null ? "" : raw;

        String normalized = FORMATTING.matcher(original)
                .replaceAll("")
                .replace('\u00A0', ' ')
                .trim();

        return new Result(
                original,
                normalized,
                type == null ? MessageType.SYSTEM : type,
                System.currentTimeMillis()
        );
    }

    public record Result(
            String raw,
            String text,
            MessageType type,
            long receivedAt
    ) {
        public boolean hasContent() {
            return !text.isBlank();
        }

        public boolean contains(String value) {
            return value != null && text.contains(value);
        }
    }
}
