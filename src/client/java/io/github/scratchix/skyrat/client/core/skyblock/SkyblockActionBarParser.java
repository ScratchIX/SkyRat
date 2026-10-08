package io.github.scratchix.skyrat.client.core.skyblock;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SkyblockActionBarParser {

    private static final char HEALTH_GLYPH = '\uE010';
    private static final char DEFENSE_GLYPH = '\uE008';
    private static final char MANA_GLYPH = '\uE003';
    private static final char MANA_OVERFLOW_GLYPH = '\uE017';
    private static final char VITALITY_GLYPH = '\uE028';

    private static final Pattern RESOURCE =
            Pattern.compile("(\\d[\\d,]*)\\s*/\\s*(\\d[\\d,]*)");
    private static final Pattern NUMBER =
            Pattern.compile("(\\d[\\d,]*)");

    private SkyblockActionBarParser() {
    }

    public static ParseResult parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return new ParseResult(null, null, null, null, null);
        }

        String text = stripFormatting(raw);

        Resource health = parseResourceBeforeGlyph(text, HEALTH_GLYPH);
        Integer defense = parseNumberBeforeGlyph(text, DEFENSE_GLYPH);
        Resource mana = parseResourceBeforeGlyph(text, MANA_GLYPH);
        Integer overflow = parseNumberBeforeGlyph(text, MANA_OVERFLOW_GLYPH);
        Resource vitality = parseResourceBeforeGlyph(text, VITALITY_GLYPH);

        return new ParseResult(health, defense, mana, overflow, vitality);
    }

    private static Resource parseResourceBeforeGlyph(String text, char glyph) {
        int index = text.indexOf(glyph);
        if (index < 0) {
            return null;
        }

        String before = text.substring(0, index);
        Matcher matcher = RESOURCE.matcher(before);
        Resource result = null;

        while (matcher.find()) {
            result = new Resource(
                    parseInt(matcher.group(1)),
                    parseInt(matcher.group(2))
            );
        }

        return result;
    }

    private static Integer parseNumberBeforeGlyph(String text, char glyph) {
        int index = text.indexOf(glyph);
        if (index < 0) {
            return null;
        }

        String before = text.substring(0, index);
        Matcher matcher = NUMBER.matcher(before);
        Integer result = null;

        while (matcher.find()) {
            result = parseInt(matcher.group(1));
        }

        return result;
    }

    private static int parseInt(String value) {
        return Integer.parseInt(value.replace(",", ""));
    }

    private static String stripFormatting(String text) {
        return text.replaceAll("§.", "");
    }

    public record Resource(int current, int max) {
    }

    public static final class ParseResult {

        private final Resource health;
        private final Integer defense;
        private final Resource mana;
        private final Integer manaOverflow;
        private final Resource vitality;

        public ParseResult(
                Resource health,
                Integer defense,
                Resource mana,
                Integer manaOverflow,
                Resource vitality
        ) {
            this.health = health;
            this.defense = defense;
            this.mana = mana;
            this.manaOverflow = manaOverflow;
            this.vitality = vitality;
        }

        public Resource getHealth() {
            return health;
        }

        public Integer getDefense() {
            return defense;
        }

        public Resource getMana() {
            return mana;
        }

        public Integer getManaOverflow() {
            return manaOverflow;
        }

        public Resource getVitality() {
            return vitality;
        }

        public boolean hasAnyData() {
            return health != null
                    || defense != null
                    || mana != null
                    || manaOverflow != null
                    || vitality != null;
        }
    }
}
