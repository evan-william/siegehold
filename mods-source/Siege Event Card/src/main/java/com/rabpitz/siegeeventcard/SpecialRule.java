package com.rabpitz.siegeeventcard;

public enum SpecialRule {
    NONE(""),
    ETERNAL_NIGHT("The world remains at night until the run ends."),
    GRAVE_BUSTER("Undead may leave a grave that restores them to battle."),
    ADAPTIVE_CARAPACE("Enemies permanently adapt to elemental damage used against them."),
    TWIN_COMMAND("Recruit raids may unite two factions and two commanders."),
    SHARED_WOUNDS("Players divide incoming damage and healing among the active party."),
    OVERLAPPING_FRONTS("A new wave begins after three minutes even while survivors remain."),
    RULE_OF_THREE("Every third combat enemy enters the field with a mutation."),
    MORTAL_CROWN("The Defender King can no longer regenerate health."),
    TOTAL_WAR("Enemy capacity doubles, downtime vanishes, and wave rewards double."),
    APOCALYPSE_CHOIR("Every tenth wave calls every faction commander."),
    LAST_CARD_STANDING("Cards appear every wave and rejected fates empower the enemy."),
    SUDDEN_DEATH("From wave 50 onward there is no downtime and every enemy is Berserk."),
    ELEMENTAL_BIRTH("Every enemy is born with one elemental affinity and can prime reactions on players."),
    SOUL_RELAY("A fallen enemy relays twenty percent of its maximum health to a nearby ally."),
    CIVIL_WAR("Recruit raids may split into three rival factions fighting defenders and each other."),
    CHAMPIONS_BURDEN("The highest damage player is marked and hunted more aggressively."),
    ROTATING_CHAMPION("Each wave crowns one empowered player whose death permanently curses the party."),
    ARCANE_WEATHER("Each wave empowers one magic element and suppresses another."),
    INFLATION("Trade prices and wave rewards rise together for the rest of the run."),
    JACKPOT_WAVE("Every wave has a chance to become an eightfold threat with tenfold emerald rewards."),
    OATH_OF_GLASS("Players and enemies become devastatingly lethal while their maximum health collapses."),
    RELENTLESS_PURSUIT("Enemies gain stacking speed every five seconds they avoid damage; taking a hit resets it."),
    DEBT_OF_DAWN("Every third cleared wave demands a pooled emerald tribute or permanently empowers the horde."),
    BLACK_SUN("Day and night alternate by wave, empowering opposite elements while the horde inherits a brutal phase buff."),
    DIPLOMATION("Wounded recruits may betray their banner, while unarmed defenders can persuade leaderless enemies to defect.");

    private final String description;

    SpecialRule(String description) {
        this.description = description;
    }

    public String description() {
        return description;
    }
}
