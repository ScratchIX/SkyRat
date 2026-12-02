
package io.github.scratchix.skyrat.client.core.skyblock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SkyblockScoreboardParser {

    private static final Pattern FORMATTING =
            Pattern.compile("(?i)§[0-9a-fk-or]");

    private static final Pattern KEY_VALUE =
            Pattern.compile("^\\s*([^:]+?)\\s*:\\s*(.*?)\\s*$");

    private SkyblockScoreboardParser() {
    }

    public static Result parse(List<String> rawLines) {
        if (rawLines == null || rawLines.isEmpty()) {
            return new Result(List.of(), Map.of());
        }

        List<String> lines = new ArrayList<>();
        Map<String, String> values = new LinkedHashMap<>();

        for (String raw : rawLines) {
            if (raw == null) {
                continue;
            }

            String clean = normalize(raw);

            if (clean.isBlank()) {
                continue;
            }

            lines.add(clean);

            Matcher matcher = KEY_VALUE.matcher(clean);

            if (matcher.matches()) {
                String key = matcher.group(1).trim();
                String value = matcher.group(2).trim();

                if (!key.isEmpty() && !value.isEmpty()) {
                    values.put(key, value);
                }
            }
        }

        return new Result(lines, values);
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
            List<String> lines,
            Map<String, String> values
    ) {
        public Result {
            lines = List.copyOf(lines);
            values = Collections.unmodifiableMap(
                    new LinkedHashMap<>(values)
            );
        }

        public String get(String key) {
            return values.get(key);
        }

        public boolean has(String key) {
            return values.containsKey(key);
        }

        public boolean hasData() {
            return !lines.isEmpty();
        }
    }
}
