package io.github.scratchix.skyrat.client.feature.general;

public enum StatsStat {

    // =========================
    // GENERAL
    // =========================

    HEALTH("Health", "❤", "General"),
    MANA("Mana", "✎", "General"),
    INTELLIGENCE("Intelligence", "✎", "General"),
    SPEED("Speed", "✦", "General"),
    DEFENSE("Defense", "❈", "General"),
    TRUE_DEFENSE("True Defense", "❈", "General"),
    HEALTH_REGEN("Health Regen", "❤", "General"),
    VITALITY("Vitality", "❤", "General"),
    MENDING("Mending", "❤", "General"),
    SWING_RANGE("Swing Range", "⚔", "General"),
    MAGIC_FIND("Magic Find", "✯", "General"),
    PET_LUCK("Pet Luck", "♣", "General"),

    // =========================
    // COMBAT
    // =========================

    STRENGTH("Strength", "❁", "Combat"),
    CRIT_CHANCE("Crit Chance", "☣", "Combat"),
    CRIT_DAMAGE("Crit Damage", "☠", "Combat"),
    ATTACK_SPEED("Attack Speed", "⚔", "Combat"),
    FEROCITY("Ferocity", "☠", "Combat"),
    ABILITY_DAMAGE("Ability Damage", "✎", "Combat"),
    HEALTH_DAMAGE("Health Damage", "❤", "Combat"),

    // =========================
    // MINING
    // =========================

    MINING_SPEED("Mining Speed", "⛏", "Mining"),
    MINING_FORTUNE("Mining Fortune", "☘", "Mining"),
    MINING_SPREAD("Mining Spread", "⛏", "Mining"),
    PRISTINE("Pristine", "✦", "Mining"),
    GEMSTONE_FORTUNE("Gemstone Fortune", "☘", "Mining"),
    GEMSTONE_SPREAD("Gemstone Spread", "⛏", "Mining"),
    MITHRIL_FORTUNE("Mithril Fortune", "☘", "Mining"),
    ORE_FORTUNE("Ore Fortune", "☘", "Mining"),

    // =========================
    // FARMING
    // =========================

    FARMING_FORTUNE("Farming Fortune", "☘", "Farming"),
    FARMING_WISDOM("Farming Wisdom", "✎", "Farming"),

    // =========================
    // FORAGING
    // =========================

    FORAGING_FORTUNE("Foraging Fortune", "☘", "Foraging"),
    FORAGING_WISDOM("Foraging Wisdom", "✎", "Foraging"),

    // =========================
    // FISHING
    // =========================

    FISHING_SPEED("Fishing Speed", "♣", "Fishing"),
    FISHING_FORTUNE("Fishing Fortune", "☘", "Fishing"),
    SEA_CREATURE_CHANCE("Sea Creature Chance", "♣", "Fishing"),
    DOUBLE_HOOK("Double Hook", "♣", "Fishing"),
    TROPHY_FISH_CHANCE("Trophy Fish Chance", "♣", "Fishing"),

    // =========================
    // DUNGEONS
    // =========================

    DUNGEON_DAMAGE("Dungeon Damage", "⚔", "Dungeons"),
    DUNGEON_DEFENSE("Dungeon Defense", "❈", "Dungeons"),
    DUNGEON_HEALTH("Dungeon Health", "❤", "Dungeons"),
    DUNGEON_INTELLIGENCE("Dungeon Intelligence", "✎", "Dungeons"),

    // =========================
    // MISC
    // =========================

    BLOCKING_POWER("Blocking Power", "❈", "Misc"),
    DAMAGE_REDUCTION("Damage Reduction", "❈", "Misc"),
    WISDOM("Wisdom", "✎", "Misc");

    private final String displayName;
    private final String icon;
    private final String category;

    StatsStat(
            String displayName,
            String icon,
            String category
    ) {
        this.displayName = displayName;
        this.icon = icon;
        this.category = category;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public String getCategory() {
        return category;
    }
}