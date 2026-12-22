package com.rabpitz.siegeeventcard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class CardRegistry {
    private static final List<EventCard> CARDS = new ArrayList<>();
    private static final Map<String, EventCard> BY_ID = new LinkedHashMap<>();

    private static final Domain[] DOMAINS = {
            new Domain("cinder", "Cinder", "Fire magic rewrites the march in smoke.", EffectType.PLAYER_FIRE_DAMAGE_PERCENT, EffectType.ENEMY_FIRE_RESIST_PERCENT),
            new Domain("frost", "Frost", "Cold law seals blood and steel.", EffectType.PLAYER_CRYO_DAMAGE_PERCENT, EffectType.ENEMY_CRYO_RESIST_PERCENT),
            new Domain("storm", "Storm", "Thunder counts every oath twice.", EffectType.PLAYER_LIGHTNING_DAMAGE_PERCENT, EffectType.ENEMY_LIGHTNING_RESIST_PERCENT),
            new Domain("blood", "Blood", "The field drinks, then bargains back.", EffectType.PLAYER_BLOOD_DAMAGE_PERCENT, EffectType.ENEMY_BLOOD_RESIST_PERCENT),
            new Domain("holy", "Solar", "Radiance blesses one side and exposes the other.", EffectType.PLAYER_HOLY_DAMAGE_PERCENT, EffectType.ENEMY_HOLY_RESIST_PERCENT),
            new Domain("void", "Void", "Space bends around the next mistake.", EffectType.PLAYER_ENDER_DAMAGE_PERCENT, EffectType.ENEMY_ENDER_RESIST_PERCENT),
            new Domain("wildroot", "Wildroot", "Roots crawl under the siege road.", EffectType.PLAYER_NATURE_DAMAGE_PERCENT, EffectType.ENEMY_NATURE_RESIST_PERCENT),
            new Domain("tide", "Tide", "Water pressure turns the ground into a debt.", EffectType.PLAYER_AQUA_DAMAGE_PERCENT, EffectType.ENEMY_AQUA_RESIST_PERCENT),
            new Domain("abyss", "Abyss", "Deep gravity answers from below.", EffectType.PLAYER_ABYSSAL_DAMAGE_PERCENT, EffectType.ENEMY_ABYSSAL_RESIST_PERCENT),
            new Domain("sculk", "Sculk", "The dark listens, then repeats.", EffectType.PLAYER_ELDRITCH_DAMAGE_PERCENT, EffectType.ENEMY_ELDRITCH_RESIST_PERCENT),
            new Domain("clockwork", "Clockwork", "Technomancy audits the war machine.", EffectType.PLAYER_TECHNO_DAMAGE_PERCENT, EffectType.ENEMY_TECHNO_RESIST_PERCENT),
            new Domain("commander", "Commander", "Enemy officers get new orders and new costs.", EffectType.PLAYER_DAMAGE_PERCENT, EffectType.ENEMY_MAGIC_RESIST_PERCENT),
            new Domain("undead", "Grave", "The dead learn formation discipline.", EffectType.PLAYER_HOLY_DAMAGE_PERCENT, EffectType.ENEMY_KNOCKBACK_RESIST_PERCENT),
            new Domain("projectile", "Ballistic", "Every arrow and bolt asks for interest.", EffectType.PLAYER_PROJECTILE_DAMAGE_PERCENT, EffectType.ENEMY_PROJECTILE_DAMAGE_PERCENT),
            new Domain("recruit", "Banner", "Defenders fight harder, but the enemy adapts.", EffectType.RECRUIT_DAMAGE_PERCENT, EffectType.ENEMY_DAMAGE_PERCENT),
            new Domain("economy", "Royal Mint", "The run becomes richer and meaner.", EffectType.REWARD_EMERALD_PERCENT, EffectType.ENEMY_MAX_HEALTH_PERCENT),
            new Domain("mana", "Mana Well", "The spell economy shifts under every caster.", EffectType.PLAYER_MANA_REGEN_PERCENT, EffectType.ENEMY_MAGIC_RESIST_PERCENT),
            new Domain("glass", "Glass Crown", "Power rises while safety cracks.", EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, EffectType.ENEMY_DAMAGE_PERCENT),
            new Domain("siege", "Siege Engine", "The war machine reinforces both battle lines.", EffectType.RECRUIT_KNOCKBACK_RESIST_PERCENT, EffectType.ENEMY_ARMOR_PERCENT),
            new Domain("infernal", "Infernal", "A terrible option smiles like treasure.", EffectType.PLAYER_DAMAGE_PERCENT, EffectType.ENEMY_LIFESTEAL_PERCENT)
    };

    // Twenty rewards crossed with ten distinct prices creates 200 gameplay profiles.
    // Every profile is then expressed through every domain, producing broad variety
    // without inventing effects that have no runtime handler.
    private static final ScenarioFamily[] FAMILIES = {
            new ScenarioFamily("ironhide", "Ironhide", "Steel remembers every blow.", EffectType.PLAYER_ARMOR_PERCENT, 1),
            new ScenarioFamily("warcry", "Warcry", "The line advances behind one shared roar.", EffectType.PLAYER_DAMAGE_PERCENT, 1),
            new ScenarioFamily("quicksilver", "Quicksilver", "Weapons answer before thought catches up.", EffectType.PLAYER_ATTACK_SPEED_PERCENT, 1),
            new ScenarioFamily("deadeye", "Deadeye", "Distance becomes a weapon of state.", EffectType.PLAYER_PROJECTILE_DAMAGE_PERCENT, 1),
            new ScenarioFamily("starwell", "Starwell", "Raw spellcraft floods every willing hand.", EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 1),
            new ScenarioFamily("deepwell", "Deepwell", "The army drinks from a deeper reserve.", EffectType.PLAYER_MAX_MANA_PERCENT, 1),
            new ScenarioFamily("living_spring", "Living Spring", "Spent mana returns with unnatural haste.", EffectType.PLAYER_MANA_REGEN_PERCENT, 1),
            new ScenarioFamily("red_harvest", "Red Harvest", "Every wound pays a portion back.", EffectType.PLAYER_LIFESTEAL_PERCENT, 1),
            new ScenarioFamily("second_breath", "Second Breath", "Healing takes hold with renewed force.", EffectType.PLAYER_HEALING_PERCENT, 1),
            new ScenarioFamily("anchored_soul", "Anchored Soul", "No impact easily moves the chosen.", EffectType.PLAYER_KNOCKBACK_RESIST_PERCENT, 1),
            new ScenarioFamily("banner_host", "Banner Host", "Defender steel gathers under one order.", EffectType.RECRUIT_DAMAGE_PERCENT, 1),
            new ScenarioFamily("arcane_brigade", "Arcane Brigade", "Recruit spells march in disciplined volleys.", EffectType.RECRUIT_MAGIC_DAMAGE_PERCENT, 1),
            new ScenarioFamily("arrow_levy", "Arrow Levy", "Every defender quiver is counted twice.", EffectType.RECRUIT_PROJECTILE_DAMAGE_PERCENT, 1),
            new ScenarioFamily("stalwart_muster", "Stalwart Muster", "The defending host refuses to thin.", EffectType.RECRUIT_HEALTH_PERCENT, 1),
            new ScenarioFamily("marching_wind", "Marching Wind", "Defender formations move as one body.", EffectType.RECRUIT_SPEED_PERCENT, 1),
            new ScenarioFamily("stone_standard", "Stone Standard", "The banner teaches bodies to endure.", EffectType.RECRUIT_RESISTANCE_PERCENT, 1),
            new ScenarioFamily("rust_plague", "Rust Plague", "Enemy plate crumbles at every seam.", EffectType.ENEMY_ARMOR_PERCENT, -1),
            new ScenarioFamily("mire_march", "Mire March", "The attacking host sinks into the road.", EffectType.ENEMY_SPEED_PERCENT, -1),
            new ScenarioFamily("withered_host", "Withered Host", "Enemy recovery curdles into weakness.", EffectType.ENEMY_HEALING_PERCENT, -1),
            new ScenarioFamily("royal_mint", "Royal Mint", "The crown pays well for impossible odds.", EffectType.REWARD_EMERALD_PERCENT, 1)
    };

    private static final ScenarioForm[] FORMS = {
            new ScenarioForm("titan_clause", "Titan Clause", "The horde buys the bargain with larger bodies.", EffectType.ENEMY_MAX_HEALTH_PERCENT, 1),
            new ScenarioForm("razor_tax", "Razor Tax", "Every enemy strike carries a sharper tax.", EffectType.ENEMY_DAMAGE_PERCENT, 1),
            new ScenarioForm("frenzy_law", "Frenzy Law", "Enemy weapons accelerate under the decree.", EffectType.ENEMY_ATTACK_SPEED_PERCENT, 1),
            new ScenarioForm("ballistic_debt", "Ballistic Debt", "Hostile volleys gain punishing momentum.", EffectType.ENEMY_PROJECTILE_DAMAGE_PERCENT, 1),
            new ScenarioForm("warded_seal", "Warded Seal", "The enemy learns to resist hostile magic.", EffectType.ENEMY_MAGIC_RESIST_PERCENT, 1),
            new ScenarioForm("vampire_tithe", "Vampire Tithe", "Enemy bloodletting now repairs the attacker.", EffectType.ENEMY_LIFESTEAL_PERCENT, 1),
            new ScenarioForm("open_gates", "Open Gates", "Enemy formations advance with greater speed.", EffectType.ENEMY_SPEED_PERCENT, 1),
            new ScenarioForm("commanders_due", "Commander's Due", "Officers receive a fortress of flesh.", EffectType.COMMANDER_HEALTH_PERCENT, 1),
            new ScenarioForm("tyrants_edge", "Tyrant's Edge", "Commanders answer personally with greater force.", EffectType.COMMANDER_DAMAGE_PERCENT, 1),
            new ScenarioForm("leaden_boots", "Leaden Boots", "Victory is purchased with player mobility.", EffectType.PLAYER_SPEED_PERCENT, -1)
    };

    private static final SupplementalStat[] SUPPLEMENTAL_STATS = {
            new SupplementalStat(EffectType.PLAYER_CRIT_CHANCE_PERCENT, 2, 2),
            new SupplementalStat(EffectType.PLAYER_CRIT_DAMAGE_PERCENT, 6, 5),
            new SupplementalStat(EffectType.RECRUIT_ATTACK_SPEED_PERCENT, 5, 4),
            new SupplementalStat(EffectType.RECRUIT_LIFESTEAL_PERCENT, 3, 3),
            new SupplementalStat(EffectType.PLAYER_MANA_COST_REDUCTION_PERCENT, 3, 3)
    };

    private static final SupplementalStat[] SPECIAL_LAW_REWARDS = {
            new SupplementalStat(EffectType.PLAYER_DAMAGE_PERCENT, 3, 2),
            new SupplementalStat(EffectType.PLAYER_PROJECTILE_DAMAGE_PERCENT, 3, 2),
            new SupplementalStat(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 3, 2),
            new SupplementalStat(EffectType.PLAYER_MAX_HEALTH_PERCENT, 4, 2),
            new SupplementalStat(EffectType.PLAYER_ARMOR_PERCENT, 3, 2),
            new SupplementalStat(EffectType.PLAYER_SPEED_PERCENT, 2, 1),
            new SupplementalStat(EffectType.PLAYER_ATTACK_SPEED_PERCENT, 2, 2),
            new SupplementalStat(EffectType.PLAYER_CRIT_CHANCE_PERCENT, 1, 1),
            new SupplementalStat(EffectType.PLAYER_CRIT_DAMAGE_PERCENT, 4, 3),
            new SupplementalStat(EffectType.PLAYER_LIFESTEAL_PERCENT, 1, 1),
            new SupplementalStat(EffectType.PLAYER_HEALING_PERCENT, 3, 2),
            new SupplementalStat(EffectType.PLAYER_MAX_MANA_PERCENT, 4, 2),
            new SupplementalStat(EffectType.PLAYER_MANA_REGEN_PERCENT, 4, 2),
            new SupplementalStat(EffectType.PLAYER_COOLDOWN_REDUCTION_PERCENT, 2, 1),
            new SupplementalStat(EffectType.PLAYER_CAST_SPEED_PERCENT, 2, 1),
            new SupplementalStat(EffectType.PLAYER_MANA_COST_REDUCTION_PERCENT, 2, 1),
            new SupplementalStat(EffectType.RECRUIT_DAMAGE_PERCENT, 4, 2),
            new SupplementalStat(EffectType.RECRUIT_HEALTH_PERCENT, 5, 3),
            new SupplementalStat(EffectType.RECRUIT_ATTACK_SPEED_PERCENT, 3, 2),
            new SupplementalStat(EffectType.RECRUIT_LIFESTEAL_PERCENT, 2, 1),
            new SupplementalStat(EffectType.REWARD_EMERALD_PERCENT, 5, 4)
    };

    private CardRegistry() {
    }

    public static void bootstrap() {
        if (!CARDS.isEmpty()) {
            return;
        }
        for (int domain = 0; domain < DOMAINS.length; domain++) {
            for (int family = 0; family < FAMILIES.length; family++) {
                for (int form = 0; form < FORMS.length; form++) {
                    int profile = family * FORMS.length + form;
                    int idx = domain * (FAMILIES.length * FORMS.length) + profile;
                    String rarity = rarity(idx, domain, profile);
                    Domain d = DOMAINS[domain];
                    ScenarioFamily f = FAMILIES[family];
                    ScenarioForm price = FORMS[form];
                    String id = d.id + "_" + f.id + "_" + price.id;
                    String name = d.name + " " + f.name + ": " + price.name;
                    String flavor = d.flavor + " " + f.flavor + " " + price.flavor;
                    register(new EventCard(id, name, rarity, flavor, buildEffects(idx, domain, family, form, rarity)));
                }
            }
        }
        registerSpecialCards();
    }

    public static EventCard byId(String id) {
        bootstrap();
        return BY_ID.get(id);
    }

    public static List<EventCard> all() {
        bootstrap();
        return Collections.unmodifiableList(CARDS);
    }

    public static List<EventCard> pickDraft(long seed, int wave, List<String> alreadyApplied) {
        bootstrap();
        if (wave > 0 && wave % 10 == 0) {
            return pickSpecialDraft(seed, wave, alreadyApplied);
        }
        ArrayList<EventCard> normalPool = new ArrayList<>();
        ArrayList<EventCard> specialPool = new ArrayList<>();
        for (EventCard card : CARDS) {
            if (alreadyApplied.contains(card.id()) || !rarityUnlocked(card.rarity(), wave)
                    || conflictsWithWorldLaw(card, alreadyApplied)) {
                continue;
            }
            if (card.deck() == CardDeck.SPECIAL) {
                specialPool.add(card);
            } else {
                normalPool.add(card);
            }
        }
        Random shuffle = new Random(seed ^ (wave * 341873128712L));
        Collections.shuffle(normalPool, shuffle);
        Collections.shuffle(specialPool, shuffle);
        ArrayList<EventCard> draft = new ArrayList<>();
        Random roll = new Random(seed ^ (wave * 92837111L) ^ 0x5EEDCADEL);
        ArrayList<String> domains = new ArrayList<>();
        int normalCursor = 0;
        int specialCursor = 0;
        while (draft.size() < 4 && (normalCursor < normalPool.size() || specialCursor < specialPool.size())) {
            if (specialCursor < specialPool.size() && roll.nextInt(100) == 0) {
                EventCard special = specialPool.get(specialCursor++);
                draft.add(roll(special, roll, wave, draft.size()));
                continue;
            }
            if (normalCursor >= normalPool.size()) {
                break;
            }
            EventCard candidate = normalPool.get(normalCursor++);
            String domain = cardDomain(candidate.id());
            if (domains.contains(domain)) {
                continue;
            }
            draft.add(roll(candidate, roll, wave, draft.size()));
            domains.add(domain);
        }
        for (EventCard candidate : normalPool) {
            if (draft.size() == 4) {
                break;
            }
            if (draft.stream().noneMatch(card -> card.id().equals(candidate.id()))) {
                draft.add(roll(candidate, roll, wave, draft.size()));
            }
        }
        return draft;
    }

    public static EventCard pickForced(long seed, int wave, List<String> alreadyApplied,
                                       CardDeck deck, String rarity) {
        bootstrap();
        ArrayList<EventCard> pool = new ArrayList<>();
        for (EventCard card : CARDS) {
            if (card.deck() == deck && card.rarity().equalsIgnoreCase(rarity)
                    && !alreadyApplied.contains(card.id())
                    && !conflictsWithWorldLaw(card, alreadyApplied)) {
                pool.add(card);
            }
        }
        if (pool.isEmpty()) return null;
        Random random = new Random(seed ^ rarity.toLowerCase(java.util.Locale.ROOT).hashCode() ^ deck.ordinal() * 73428767L);
        EventCard selected = pool.get(random.nextInt(pool.size()));
        return roll(selected, random, wave, 0);
    }

    public static EventCard pickForcedRule(long seed, int wave, List<String> alreadyApplied, SpecialRule rule) {
        bootstrap();
        ArrayList<EventCard> pool = new ArrayList<>();
        for (EventCard card : CARDS) {
            if (card.deck() == CardDeck.SPECIAL && card.specialRule() == rule
                    && !alreadyApplied.contains(card.id())
                    && !conflictsWithWorldLaw(card, alreadyApplied)) {
                pool.add(card);
            }
        }
        if (pool.isEmpty()) return null;
        Random random = new Random(seed ^ rule.ordinal() * 982451653L);
        EventCard selected = pool.get(random.nextInt(pool.size()));
        return roll(selected, random, wave, 0);
    }
    private static List<EventCard> pickSpecialDraft(long seed, int wave, List<String> alreadyApplied) {
        ArrayList<EventCard> pool = new ArrayList<>();
        for (EventCard card : CARDS) {
            if (card.deck() == CardDeck.SPECIAL && !alreadyApplied.contains(card.id())
                    && specialRarityUnlocked(card.rarity(), wave) && !conflictsWithWorldLaw(card, alreadyApplied)) {
                pool.add(card);
            }
        }
        Random random = new Random(seed ^ (wave * 73428767L) ^ 0x51EC1A1L);
        Collections.shuffle(pool, random);
        ArrayList<EventCard> draft = new ArrayList<>();
        for (EventCard card : pool) {
            draft.add(roll(card, random, wave, draft.size()));
            if (draft.size() == 4) {
                break;
            }
        }
        return draft;
    }

    private static boolean specialRarityUnlocked(String rarity, int wave) {
        return switch (rarity) {
            case "Infernal" -> wave >= 30;
            case "Mythic" -> wave >= 20;
            default -> true;
        };
    }

    private static boolean rarityUnlocked(String rarity, int wave) {
        return switch (rarity) {
            case "Infernal" -> wave >= 24;
            case "Mythic" -> wave >= 12;
            case "Epic" -> wave >= 6;
            default -> true;
        };
    }

    private static String cardDomain(String id) {
        int split = id.indexOf('_');
        return split < 0 ? id : id.substring(0, split);
    }

    private static void register(EventCard card) {
        if (BY_ID.containsKey(card.id())) {
            throw new IllegalStateException("Duplicate siege event card id: " + card.id());
        }
        CARDS.add(card);
        BY_ID.put(card.id(), card);
    }

    private static String rarity(int idx, int domain, int archetype) {
        int roll = Math.floorMod(idx * 37 + domain * 19 + archetype * 11 + 7, 100);
        if (roll >= 98) return "Infernal";
        if (roll >= 91) return "Mythic";
        if (roll >= 78) return "Epic";
        if (roll >= 58) return "Rare";
        if (roll >= 32) return "Uncommon";
        return "Common";
    }

    private static EventCard roll(EventCard template, Random random, int wave, int slot) {
        ArrayList<CardEffect> effects = new ArrayList<>();
        for (CardEffect effect : template.effects()) {
            effects.add(new CardEffect(effect.type(), rollAmount(effect.type(), effect.amount(), template.rarity(), random, wave)));
        }
        if (template.deck() == CardDeck.SPECIAL) {
            addSpecialLawRewards(effects, template.rarity(), random, wave);
        }
        String flavor = template.flavor() + " Rolled values are locked for this vote.";
        return new EventCard(template.id(), template.name(), template.rarity(), flavor, effects, template.deck(), template.specialRule());
    }

    private static void addSpecialLawRewards(List<CardEffect> effects, String rarity, Random random, int wave) {
        int tier = rarityTier(rarity);
        int rewardCount = Math.min(6, 5 + tier / 3);
        ArrayList<SupplementalStat> pool = new ArrayList<>(List.of(SPECIAL_LAW_REWARDS));
        pool.removeIf(reward -> effects.stream().anyMatch(effect -> effect.type() == reward.type));
        Collections.shuffle(pool, random);
        for (int i = 0; i < rewardCount; i++) {
            SupplementalStat reward = pool.get(i);
            int base = reward.base + tier * reward.perTier;
            addOrMerge(effects, reward.type, rollAmount(reward.type, base, rarity, random, wave));
        }
    }

    static List<CardEffect> legacySpecialLawRewards(EventCard card) {
        if (card == null || card.deck() != CardDeck.SPECIAL) return List.of();
        int tier = rarityTier(card.rarity());
        int rewardCount = Math.min(6, 5 + tier / 3);
        ArrayList<SupplementalStat> pool = new ArrayList<>(List.of(SPECIAL_LAW_REWARDS));
        pool.removeIf(reward -> card.effects().stream().anyMatch(effect -> effect.type() == reward.type));
        Collections.shuffle(pool, new Random(0x51EC1A1L ^ card.id().hashCode()));
        ArrayList<CardEffect> rewards = new ArrayList<>();
        for (int i = 0; i < rewardCount; i++) {
            SupplementalStat reward = pool.get(i);
            rewards.add(new CardEffect(reward.type, reward.base + tier * reward.perTier));
        }
        return rewards;
    }

    private static int rollAmount(EffectType type, int base, String rarity, Random random, int wave) {
        int tier = rarityTier(rarity);
        int sign = base < 0 ? -1 : 1;
        int magnitude = Math.abs(base);
        int min;
        int max;
        switch (type) {
            case ALWAYS_NIGHT -> {
                return 1;
            }
            case PLAYER_PERMANENT_SLOWNESS_LEVEL, ENEMY_PERMANENT_SLOWNESS_LEVEL -> {
                min = Math.max(1, magnitude);
                max = Math.max(min, Math.min(4, magnitude + tier / 2));
            }
            case SKILL_TREE_POINTS -> {
                min = 2 + tier * 2;
                max = 5 + tier * 5 + wave / 12;
            }
            case WAVE_CAP_FLAT -> {
                min = 2 + tier;
                max = 5 + tier * 4;
            }
            case NEXT_WAVE_ELITE_FLAT -> {
                min = 1;
                max = 1 + tier;
            }
            default -> {
                int spread = Math.max(2, magnitude / 3);
                min = Math.max(1, magnitude - spread);
                max = Math.max(min, magnitude + spread + tier);
            }
        }
        return sign * (min + random.nextInt(Math.max(1, max - min + 1)));
    }

    private static void registerSpecialCards() {
        register(EventCard.special("special_midnight_decree", "Midnight Decree", "Mythic",
                "The sun is dismissed by royal sentence. From now on, the run stays under night.",
                SpecialRule.ETERNAL_NIGHT,
                List.of(
                        new CardEffect(EffectType.ALWAYS_NIGHT, 1),
                        new CardEffect(EffectType.PLAYER_ENDER_DAMAGE_PERCENT, 18),
                        new CardEffect(EffectType.PLAYER_BLOOD_DAMAGE_PERCENT, 12),
                        new CardEffect(EffectType.ENEMY_SPEED_PERCENT, 10)
                )));
        register(new EventCard("special_mana_famine", "Mana Famine", "Epic",
                "Every caster feels the well run shallow, but sharper magic leaks through the cracks.",
                List.of(
                        new CardEffect(EffectType.PLAYER_MAX_MANA_PERCENT, -22),
                        new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 14),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 18)
                )));
        register(new EventCard("special_leaden_pilgrimage", "Leaden Pilgrimage", "Rare",
                "Players march heavier forever, trading speed for sturdier bodies and better damage.",
                List.of(
                        new CardEffect(EffectType.PLAYER_PERMANENT_SLOWNESS_LEVEL, 1),
                        new CardEffect(EffectType.PLAYER_ARMOR_PERCENT, 18),
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 9)
                )));
        register(new EventCard("special_mirebound_horde", "Mirebound Horde", "Rare",
                "The enemy army sinks into cursed mud, but their bodies harden against the delay.",
                List.of(
                        new CardEffect(EffectType.ENEMY_PERMANENT_SLOWNESS_LEVEL, 1),
                        new CardEffect(EffectType.ENEMY_ARMOR_PERCENT, 20),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 18)
                )));
        register(new EventCard("special_broken_hourglass", "Broken Hourglass", "Mythic",
                "Time itself drags its feet. Everyone slows, but player spellcasting gains raw force.",
                List.of(
                        new CardEffect(EffectType.PLAYER_PERMANENT_SLOWNESS_LEVEL, 1),
                        new CardEffect(EffectType.ENEMY_PERMANENT_SLOWNESS_LEVEL, 2),
                        new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 25),
                        new CardEffect(EffectType.ENEMY_MAGIC_RESIST_PERCENT, 14)
                )));
        register(new EventCard("special_empty_veins", "Empty Veins Covenant", "Infernal",
                "Mana capacity collapses, but every successful spell hits like a desperate oath.",
                List.of(
                        new CardEffect(EffectType.PLAYER_MAX_MANA_PERCENT, -45),
                        new CardEffect(EffectType.PLAYER_MANA_REGEN_PERCENT, -18),
                        new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 42),
                        new CardEffect(EffectType.ENEMY_LIFESTEAL_PERCENT, 10)
                )));
        register(new EventCard("special_stillborn_charge", "Stillborn Charge", "Epic",
                "The attacking army loses momentum, then compensates with heavier ranged pressure.",
                List.of(
                        new CardEffect(EffectType.ENEMY_PERMANENT_SLOWNESS_LEVEL, 1),
                        new CardEffect(EffectType.ENEMY_PROJECTILE_DAMAGE_PERCENT, 28),
                        new CardEffect(EffectType.RECRUIT_PROJECTILE_DAMAGE_PERCENT, 18)
                )));
        register(new EventCard("astral_mortgage", "Astral Mortgage", "Mythic",
                "A deeper mana reserve is purchased with a battlefield that learns to resist it.",
                List.of(
                        new CardEffect(EffectType.PLAYER_MAX_MANA_PERCENT, 34),
                        new CardEffect(EffectType.PLAYER_CAST_SPEED_PERCENT, 18),
                        new CardEffect(EffectType.ENEMY_MAGIC_RESIST_PERCENT, 24)
                )));
        register(new EventCard("doomsday_dividend", "Doomsday Dividend", "Infernal",
                "Every victory pays obscenely well while the horde inherits the debt in blood.",
                List.of(
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 90),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 52),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 34)
                )));
        register(EventCard.special("special_red_moon_tax", "Red Moon Tax", "Infernal",
                "Night locks in and blood magic rises, but enemy lifesteal becomes a permanent threat.",
                SpecialRule.ETERNAL_NIGHT,
                List.of(
                        new CardEffect(EffectType.ALWAYS_NIGHT, 1),
                        new CardEffect(EffectType.PLAYER_BLOOD_DAMAGE_PERCENT, 35),
                        new CardEffect(EffectType.PLAYER_ENDER_DAMAGE_PERCENT, 20),
                        new CardEffect(EffectType.ENEMY_LIFESTEAL_PERCENT, 18),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 12)
                )));
        register(EventCard.special("special_grave_buster", "Grave Buster", "Uncommon",
                "Death leaves a door behind, and the dead have learned to knock.", SpecialRule.GRAVE_BUSTER,
                List.of(new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 26), new CardEffect(EffectType.PLAYER_ARMOR_PERCENT, -6))));
        register(EventCard.special("special_adaptive_carapace", "Adaptive Carapace", "Rare",
                "The horde records every element and grows a new shell around the answer.", SpecialRule.ADAPTIVE_CARAPACE,
                List.of(new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 18), new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 12))));
        register(EventCard.special("special_twin_command", "Twin Command", "Rare",
                "Recruit raids gain a 30% chance to unite two factions at separate fronts. Soldier budget is split and the second commander is additional. Normal unlocks apply: Dynasty wave 20, Dragon wave 30, Hexbound wave 40.", SpecialRule.TWIN_COMMAND,
                List.of(new CardEffect(EffectType.COMMANDER_HEALTH_PERCENT, 28), new CardEffect(EffectType.RECRUIT_DAMAGE_PERCENT, 18))));
        register(EventCard.special("special_shared_wounds", "Shared Wounds", "Epic",
                "No defender suffers alone, and no healing belongs to only one body.", SpecialRule.SHARED_WOUNDS,
                List.of(new CardEffect(EffectType.PLAYER_HEALING_PERCENT, 28), new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 12))));
        register(EventCard.special("special_overlapping_fronts", "Overlapping Fronts", "Epic",
                "Three minutes is all a battlefield receives before the next one arrives.", SpecialRule.OVERLAPPING_FRONTS,
                List.of(new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 28), new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 45), new CardEffect(EffectType.ENEMY_SPEED_PERCENT, 14))));
        register(EventCard.special("special_eternal_night", "Eternal Night", "Mythic",
                "Dawn is removed from the rules of the run.", SpecialRule.ETERNAL_NIGHT,
                List.of(new CardEffect(EffectType.ALWAYS_NIGHT, 1), new CardEffect(EffectType.PLAYER_ENDER_DAMAGE_PERCENT, 28), new CardEffect(EffectType.PLAYER_BLOOD_DAMAGE_PERCENT, 22), new CardEffect(EffectType.ENEMY_SPEED_PERCENT, 12))));
        register(EventCard.special("special_rule_of_three", "Rule of Three", "Mythic",
                "Every third soldier crosses the threshold changed by war.", SpecialRule.RULE_OF_THREE,
                List.of(new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 20), new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 22))));
        register(EventCard.special("special_mortal_crown", "The Mortal Crown", "Infernal",
                "The King loses the right to heal, and every defender is ordered to become the blade.", SpecialRule.MORTAL_CROWN,
                List.of(new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 120), new CardEffect(EffectType.PLAYER_ATTACK_SPEED_PERCENT, 34), new CardEffect(EffectType.PLAYER_ARMOR_PERCENT, -20))));
        register(EventCard.special("special_total_war", "Total War", "Infernal",
                "Capacity doubles, rest ends, and every reward is paid twice.", SpecialRule.TOTAL_WAR,
                List.of(new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 32), new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 25))));
        register(EventCard.special("special_apocalypse_choir", "Apocalypse Choir", "Infernal",
                "Every tenth horn is answered by every commander at once.", SpecialRule.APOCALYPSE_CHOIR,
                List.of(new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 34), new CardEffect(EffectType.COMMANDER_HEALTH_PERCENT, 42), new CardEffect(EffectType.COMMANDER_DAMAGE_PERCENT, 32))));
        register(EventCard.special("special_last_card_standing", "Last Card Standing", "Infernal",
                "Fate returns every wave, and every rejected future joins the enemy.", SpecialRule.LAST_CARD_STANDING,
                List.of(new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 38), new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 20))));
        register(EventCard.special("special_sudden_death", "Sudden Death", "Infernal",
                "Wave fifty breaks the clock. The horde enters permanent frenzy and no silence remains between waves.", SpecialRule.SUDDEN_DEATH,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 70),
                        new CardEffect(EffectType.PLAYER_ATTACK_SPEED_PERCENT, 45),
                        new CardEffect(EffectType.PLAYER_SPEED_PERCENT, 20),
                        new CardEffect(EffectType.PLAYER_LIFESTEAL_PERCENT, 18),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 80),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 70),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 65),
                        new CardEffect(EffectType.ENEMY_ATTACK_SPEED_PERCENT, 55),
                        new CardEffect(EffectType.ENEMY_SPEED_PERCENT, 30),
                        new CardEffect(EffectType.ENEMY_LIFESTEAL_PERCENT, 15))));
        register(EventCard.special("special_elemental_birth", "Elemental Birth", "Rare",
                "Every hostile soul is born under a random element. Five percent of its strike becomes true elemental pressure.", SpecialRule.ELEMENTAL_BIRTH,
                List.of(
                        new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 15),
                        new CardEffect(EffectType.PLAYER_HEALING_PERCENT, 8),
                        new CardEffect(EffectType.ENEMY_MAGIC_RESIST_PERCENT, 12),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 8))));
        register(EventCard.special("special_soul_relay", "Soul Relay", "Epic",
                "Death is not lost; twenty percent of a fallen enemy's maximum health surges into its nearest ally.", SpecialRule.SOUL_RELAY,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 20),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 25),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 30),
                        new CardEffect(EffectType.ENEMY_HEALING_PERCENT, 25))));
        register(EventCard.special("special_civil_war", "Civil War", "Mythic",
                "Recruit raids gain a 30% chance to fracture into three rival fronts. Their commanders stay near each structure while defender recruits suffer a severe morale debuff.", SpecialRule.CIVIL_WAR,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 35),
                        new CardEffect(EffectType.RECRUIT_DAMAGE_PERCENT, 25),
                        new CardEffect(EffectType.COMMANDER_HEALTH_PERCENT, 35),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 22),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 55))));
        register(EventCard.special("special_diplomation", "Diplomation", "Epic",
                "Wounded recruits may defect. After a commander falls, empty-handed persuasion scales from 10% below 40% HP to 50% below 1% HP. A broken faction may offer its surviving force in surrender.", SpecialRule.DIPLOMATION,
                List.of(
                        new CardEffect(EffectType.RECRUIT_DAMAGE_PERCENT, 18),
                        new CardEffect(EffectType.PLAYER_HEALING_PERCENT, 10),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 14),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 24))));
        register(EventCard.special("special_champions_burden", "Champion's Burden", "Mythic",
                "The greatest damage dealer bears a visible crown and becomes the preferred prey of the entire siege.", SpecialRule.CHAMPIONS_BURDEN,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 30),
                        new CardEffect(EffectType.PLAYER_MAX_HEALTH_PERCENT, 20),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 25),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 45))));
        register(EventCard.special("special_rotating_champion", "Rotating Champion", "Epic",
                "Each wave crowns one defender with overwhelming power. If the crown falls, the whole party is scarred forever.", SpecialRule.ROTATING_CHAMPION,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 25),
                        new CardEffect(EffectType.PLAYER_HEALING_PERCENT, 30),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 20),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 50))));
        register(EventCard.special("special_arcane_weather", "Arcane Weather", "Rare",
                "Every wave raises one elemental current by fifty percent and crushes another by thirty-five percent.", SpecialRule.ARCANE_WEATHER,
                List.of(
                        new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 12),
                        new CardEffect(EffectType.PLAYER_MANA_REGEN_PERCENT, 15),
                        new CardEffect(EffectType.ENEMY_MAGIC_RESIST_PERCENT, 10))));
        register(EventCard.special("special_inflation", "Inflation", "Epic",
                "Every new wave raises merchant prices by five percent, while emerald wave rewards rise by the same measure.", SpecialRule.INFLATION,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 10),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 35),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 15))));
        register(EventCard.special("special_jackpot_wave", "Jackpot Wave", "Mythic",
                "Each wave has a ten percent chance to become a jackpot: enemies gain eightfold health and damage, emerald rewards become tenfold.", SpecialRule.JACKPOT_WAVE,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 40),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 60),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 35),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 30))));
        register(EventCard.special("special_oath_of_glass", "Oath of Glass", "Infernal",
                "Every blade becomes an executioner's edge. Defender and invader alike survive only by striking first.", SpecialRule.OATH_OF_GLASS,
                List.of(
                        new CardEffect(EffectType.PLAYER_DAMAGE_PERCENT, 200),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 200),
                        new CardEffect(EffectType.PLAYER_MAX_HEALTH_PERCENT, -55),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, -55),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 150))));
        register(EventCard.special("special_relentless_pursuit", "Relentless Pursuit", "Uncommon",
                "The horde learns momentum. Every untouched breath makes it faster until steel breaks its stride.", SpecialRule.RELENTLESS_PURSUIT,
                List.of(
                        new CardEffect(EffectType.PLAYER_ATTACK_SPEED_PERCENT, 8),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 8),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 12))));
        register(EventCard.special("special_debt_of_dawn", "Debt of Dawn", "Epic",
                "Every third victory is taxed before fate may turn again. An unpaid dawn is purchased by strengthening the horde.", SpecialRule.DEBT_OF_DAWN,
                List.of(
                        new CardEffect(EffectType.PLAYER_ARMOR_PERCENT, 12),
                        new CardEffect(EffectType.PLAYER_HEALING_PERCENT, 15),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 30),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 8))));
        register(EventCard.special("special_black_sun", "Black Sun", "Mythic",
                "Each wave overturns the sky. Black Night makes the horde swift and vampiric; White Sun armors it into a radiant siege wall.", SpecialRule.BLACK_SUN,
                List.of(
                        new CardEffect(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT, 25),
                        new CardEffect(EffectType.ENEMY_MAX_HEALTH_PERCENT, 30),
                        new CardEffect(EffectType.ENEMY_DAMAGE_PERCENT, 20),
                        new CardEffect(EffectType.REWARD_EMERALD_PERCENT, 50))));
    }

    private static boolean conflictsWithWorldLaw(EventCard card, List<String> alreadyApplied) {
        if (!isWorldLaw(card.id())) return false;
        for (String id : alreadyApplied) if (isWorldLaw(id)) return true;
        return false;
    }

    private static boolean isWorldLaw(String id) {
        return "special_midnight_decree".equals(id)
                || "special_red_moon_tax".equals(id)
                || "special_eternal_night".equals(id)
                || "special_black_sun".equals(id);
    }

    private static List<CardEffect> buildEffects(int idx, int domain, int family, int form, String rarity) {
        ArrayList<CardEffect> effects = new ArrayList<>();
        Domain d = DOMAINS[domain];
        ScenarioFamily reward = FAMILIES[family];
        ScenarioForm price = FORMS[form];
        int tier = rarityTier(rarity);

        int rewardMagnitude = 7 + tier * 6 + family % 4;
        int priceMagnitude = 9 + tier * 8 + form % 4;
        int domainReward = 5 + tier * 5 + domain % 3;
        int domainPrice = 7 + tier * 6 + domain % 4;

        addOrMerge(effects, reward.type, reward.sign * rewardMagnitude);
        addOrMerge(effects, price.type, price.sign * priceMagnitude);
        addOrMerge(effects, d.player, domainReward);
        addOrMerge(effects, d.enemy, domainPrice);
        SupplementalStat extra = SUPPLEMENTAL_STATS[Math.floorMod(idx * 13 + family * 5 + form, SUPPLEMENTAL_STATS.length)];
        addOrMerge(effects, extra.type, extra.base + tier * extra.perTier);

        if (tier >= 2) {
            EffectType tempo = (idx & 1) == 0
                    ? EffectType.PLAYER_COOLDOWN_REDUCTION_PERCENT
                    : EffectType.PLAYER_CAST_SPEED_PERCENT;
            addOrMerge(effects, tempo, 3 + tier * 3);
        }
        if (tier >= 3) {
            addOrMerge(effects, EffectType.SKILL_TREE_POINTS, 2 + tier * 2);
        }
        if (tier >= 5) {
            addOrMerge(effects, EffectType.REWARD_EMERALD_PERCENT, 24 + family % 9);
            addOrMerge(effects, EffectType.ENEMY_KNOCKBACK_RESIST_PERCENT, 18 + form * 2);
        }
        return effects;
    }

    private static void addOrMerge(List<CardEffect> effects, EffectType type, int amount) {
        for (int i = 0; i < effects.size(); i++) {
            CardEffect current = effects.get(i);
            if (current.type() == type) {
                effects.set(i, new CardEffect(type, current.amount() + amount));
                return;
            }
        }
        effects.add(new CardEffect(type, amount));
    }

    private static EffectType counterPlayer(int domain) {
        return switch (domain % 11) {
            case 0 -> EffectType.PLAYER_CRYO_DAMAGE_PERCENT;
            case 1 -> EffectType.PLAYER_FIRE_DAMAGE_PERCENT;
            case 2 -> EffectType.PLAYER_TECHNO_DAMAGE_PERCENT;
            case 3 -> EffectType.PLAYER_HOLY_DAMAGE_PERCENT;
            case 4 -> EffectType.PLAYER_BLOOD_DAMAGE_PERCENT;
            case 5 -> EffectType.PLAYER_ABYSSAL_DAMAGE_PERCENT;
            case 6 -> EffectType.PLAYER_AQUA_DAMAGE_PERCENT;
            case 7 -> EffectType.PLAYER_LIGHTNING_DAMAGE_PERCENT;
            case 8 -> EffectType.PLAYER_ENDER_DAMAGE_PERCENT;
            case 9 -> EffectType.PLAYER_NATURE_DAMAGE_PERCENT;
            default -> EffectType.PLAYER_ELDRITCH_DAMAGE_PERCENT;
        };
    }

    private static int rarityTier(String rarity) {
        return switch (rarity) {
            case "Uncommon" -> 1;
            case "Rare" -> 2;
            case "Epic" -> 3;
            case "Mythic" -> 4;
            case "Infernal" -> 5;
            default -> 0;
        };
    }

    private record Domain(String id, String name, String flavor, EffectType player, EffectType enemy) {
    }

    static int scenarioProfileCount() {
        return FAMILIES.length * FORMS.length;
    }

    private record ScenarioFamily(String id, String name, String flavor, EffectType type, int sign) {
    }

    private record ScenarioForm(String id, String name, String flavor, EffectType type, int sign) {
    }

    private record SupplementalStat(EffectType type, int base, int perTier) {
    }
}
