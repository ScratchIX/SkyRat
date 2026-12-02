
package io.github.scratchix.skyrat.client.core.skyblock;

import java.util.UUID;
import java.util.regex.Pattern;

public final class SkyblockBossBarParser {

    private static final Pattern FORMATTING =
            Pattern.compile("(?i)§[0-9a-fk-or]");

    private SkyblockBossBarParser() {
    }

    public static Result parse(
            UUID id,
            String title,
            float progress,
            String color,
            String overlay
    ) {
        String normalized = normalize(title);

        float safeProgress = Float.isFinite(progress)
                ? Math.max(0.0F, Math.min(1.0F, progress))
                : 0.0F;

        return new Result(
                id,
                title == null ? "" : title,
                normalized,
                safeProgress,
                color == null ? "" : color,
                overlay == null ? "" : overlay
        );
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }

        return FORMATTING.matcher(text)
                .replaceAll("")
                .replace('\u00A0', ' ')
                .trim();
    }

    public record Result(
            UUID id,
            String rawTitle,
            String title,
            float progress,
            String color,
            String overlay
    ) {
        public int progressPercent() {
            return Math.round(progress * 100.0F);
        }
    }
}
