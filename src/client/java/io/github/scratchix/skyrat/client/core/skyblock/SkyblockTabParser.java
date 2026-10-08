package io.github.scratchix.skyrat.client.core.skyblock;

import io.github.scratchix.skyrat.client.feature.general.StatsStat;

import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SkyblockTabParser {

    private static final Pattern STAT_PATTERN = Pattern.compile(
            "^\\s*([^:]+):\\s*[^0-9]*([0-9][0-9,]*(?:\\.[0-9]+)?)"
    );

    private SkyblockTabParser() {
    }

    public static Map<StatsStat, Double> parse(
            String text
    ) {
        Map<StatsStat, Double> result =
                new EnumMap<>(StatsStat.class);

        if (text == null || text.isBlank()) {
            return result;
        }

        String[] lines = text.split("\\R");

        for (String line : lines) {
            Matcher matcher = STAT_PATTERN.matcher(line);

            if (!matcher.find()) {
                continue;
            }

            StatsStat stat =
                    resolve(matcher.group(1).trim());

            if (stat == null) {
                continue;
            }

            try {
                double value = Double.parseDouble(
                        matcher.group(2).replace(",", "")
                );

                result.put(stat, value);
            } catch (NumberFormatException ignored) {
            }
        }

        return result;
    }

    private static StatsStat resolve(String label) {
        return switch (label) {
            case "Strength" -> StatsStat.STRENGTH;
            case "Crit Chance" -> StatsStat.CRIT_CHANCE;
            case "Crit Damage" -> StatsStat.CRIT_DAMAGE;
            case "Intelligence" -> StatsStat.INTELLIGENCE;
            case "Speed" -> StatsStat.SPEED;
            case "Defense" -> StatsStat.DEFENSE;
            case "True Defense" -> StatsStat.TRUE_DEFENSE;
            case "Health Regen" -> StatsStat.HEALTH_REGEN;
            case "Vitality" -> StatsStat.VITALITY;
            case "Mending" -> StatsStat.MENDING;
            case "Swing Range" -> StatsStat.SWING_RANGE;
            case "Magic Find" -> StatsStat.MAGIC_FIND;
            case "Pet Luck" -> StatsStat.PET_LUCK;
            case "Attack Speed" -> StatsStat.ATTACK_SPEED;
            case "Ferocity" -> StatsStat.FEROCITY;
            case "Ability Damage" -> StatsStat.ABILITY_DAMAGE;
            case "Health" -> StatsStat.HEALTH;
            case "Mining Speed" -> StatsStat.MINING_SPEED;
            case "Mining Fortune" -> StatsStat.MINING_FORTUNE;
            case "Mining Spread" -> StatsStat.MINING_SPREAD;
            case "Pristine" -> StatsStat.PRISTINE;
            case "Gemstone Fortune" -> StatsStat.GEMSTONE_FORTUNE;
            case "Gemstone Spread" -> StatsStat.GEMSTONE_SPREAD;
            case "Mithril Fortune" -> StatsStat.MITHRIL_FORTUNE;
            case "Ore Fortune" -> StatsStat.ORE_FORTUNE;
            case "Farming Fortune" -> StatsStat.FARMING_FORTUNE;
            case "Farming Wisdom" -> StatsStat.FARMING_WISDOM;
            case "Foraging Fortune" -> StatsStat.FORAGING_FORTUNE;
            case "Foraging Wisdom" -> StatsStat.FORAGING_WISDOM;
            case "Fishing Speed" -> StatsStat.FISHING_SPEED;
            case "Fishing Fortune" -> StatsStat.FISHING_FORTUNE;
            case "Sea Creature Chance" -> StatsStat.SEA_CREATURE_CHANCE;
            case "Double Hook" -> StatsStat.DOUBLE_HOOK;
            case "Trophy Fish Chance" -> StatsStat.TROPHY_FISH_CHANCE;
            case "Dungeon Damage" -> StatsStat.DUNGEON_DAMAGE;
            case "Dungeon Defense" -> StatsStat.DUNGEON_DEFENSE;
            case "Dungeon Health" -> StatsStat.DUNGEON_HEALTH;
            case "Dungeon Intelligence" -> StatsStat.DUNGEON_INTELLIGENCE;
            case "Blocking Power" -> StatsStat.BLOCKING_POWER;
            case "Damage Reduction" -> StatsStat.DAMAGE_REDUCTION;
            case "Wisdom" -> StatsStat.WISDOM;
            default -> null;
        };
    }

    public static int size(String text) {
        return parse(text).size();
    }
}
