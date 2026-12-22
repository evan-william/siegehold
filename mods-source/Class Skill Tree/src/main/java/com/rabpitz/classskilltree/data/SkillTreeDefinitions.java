package com.rabpitz.classskilltree.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class SkillTreeDefinitions {
    public static final List<String> PATHS = List.of("warrior", "archer", "mage", "rogue", "creature");
    public static final Map<String, SkillNode> NODES;
    public static final Map<String, SkillPassive> PASSIVES;

    private static final Map<String, String> ROOT_ICONS = Map.of(
            "warrior", "sword",
            "archer", "bow",
            "mage", "mana",
            "rogue", "dagger"
    );

    private static final List<Theme> WARRIOR = List.of(
            new Theme("Iron Vanguard", "minecraft:iron_chestplate", stats("max_health", 2.0, "armor", 0.35)),
            new Theme("Siege Breaker", "minecraft:iron_pickaxe", stats("melee_damage", 0.035, "knockback_resist", 0.01)),
            new Theme("Blood Guard", "minecraft:redstone", stats("life_steal", 0.006, "max_health", 1.0)),
            new Theme("Dragon Hide", "minecraft:dragon_breath", stats("armor_toughness", 0.25, "fire_spell_power", 0.015)),
            new Theme("Cavalier Rush", "minecraft:saddle", stats("movement_speed", 0.006, "melee_damage", 0.02)),
            new Theme("Banner Oath", "minecraft:blue_banner", stats("all_damage", 0.015, "spell_resist", 0.01)),
            new Theme("Trollbone Bulk", "minecraft:bone_block", stats("max_health", 2.5, "knockback_resist", 0.015)),
            new Theme("Executioner", "minecraft:diamond_axe", stats("execute_damage", 0.035, "crit_damage", 0.03)),
            new Theme("War Rhythm", "minecraft:note_block", stats("attack_speed", 0.025, "melee_damage", 0.015)),
            new Theme("Warden Wall", "minecraft:iron_block", stats("armor", 0.45, "spell_resist", 0.012))
    );

    private static final List<Theme> ARCHER = List.of(
            new Theme("Longshot", "minecraft:spyglass", stats("projectile_damage", 0.03, "far_damage", 0.035)),
            new Theme("Bodkin", "minecraft:crossbow", stats("pierce_damage", 0.045, "crit_chance", 0.006)),
            new Theme("Throwing Drill", "minecraft:trident", stats("throw_damage", 0.045, "attack_speed", 0.012)),
            new Theme("Hunter Focus", "minecraft:target", stats("crit_damage", 0.035, "projectile_damage", 0.02)),
            new Theme("Skirmisher", "minecraft:leather_boots", stats("movement_speed", 0.01, "evasion", 0.01)),
            new Theme("Dragonpiercer", "minecraft:dragon_head", stats("boss_damage", 0.03, "pierce_damage", 0.03)),
            new Theme("Arrow Economy", "minecraft:spectral_arrow", stats("luck", 0.25, "projectile_damage", 0.012)),
            new Theme("Storm String", "minecraft:lightning_rod", stats("lightning_spell_power", 0.02, "crit_chance", 0.008)),
            new Theme("Trapline", "minecraft:cobweb", stats("poison_damage", 0.02, "throw_damage", 0.02)),
            new Theme("Sharpsight", "minecraft:ender_eye", stats("far_damage", 0.04, "crit_damage", 0.02))
    );

    private static final List<Theme> MAGE = List.of(
            new Theme("Pyromancy", "minecraft:blaze_powder", stats("fire_spell_power", 0.045, "magic_damage", 0.015)),
            new Theme("Cryomancy", "minecraft:blue_ice", stats("ice_spell_power", 0.045, "spell_resist", 0.006)),
            new Theme("Stormcraft", "minecraft:lightning_rod", stats("lightning_spell_power", 0.045, "cast_speed", 0.012)),
            new Theme("Blood Rite", "minecraft:red_dye", stats("blood_spell_power", 0.045, "life_steal", 0.006)),
            new Theme("Holy Ward", "minecraft:glowstone", stats("holy_spell_power", 0.04, "healing_bonus", 0.02, "max_health", 1.4)),
            new Theme("Void Weave", "minecraft:ender_pearl", stats("ender_spell_power", 0.045, "cooldown_reduction", 0.01)),
            new Theme("Nature Root", "minecraft:azalea", stats("nature_spell_power", 0.04, "mana_efficiency", 0.012)),
            new Theme("Evocation", "minecraft:evoker_spawn_egg", stats("evocation_spell_power", 0.045, "magic_damage", 0.014)),
            new Theme("Aquamancy", "minecraft:prismarine_crystals", stats("aqua_spell_power", 0.045, "mana_efficiency", 0.012)),
            new Theme("Eldritch Weave", "minecraft:echo_shard", stats("eldritch_spell_power", 0.045, "cooldown_reduction", 0.01)),
            new Theme("Abyssal Current", "minecraft:nautilus_shell", stats("abyssal_spell_power", 0.045, "spell_resist", 0.008)),
            new Theme("Technomancy", "minecraft:redstone", stats("technomancy_spell_power", 0.045, "cast_speed", 0.012)),
            new Theme("Mana Engine", "minecraft:amethyst_shard", stats("max_mana", 8.0, "mana_efficiency", 0.018)),
            new Theme("Spellguard", "minecraft:totem_of_undying", stats("spell_resist", 0.02, "armor", 0.22))
    );

    private static final List<Theme> ROGUE = List.of(
            new Theme("Backstab", "minecraft:shears", stats("backstab_damage", 0.05, "crit_chance", 0.012)),
            new Theme("Venom", "minecraft:spider_eye", stats("poison_damage", 0.055, "crit_damage", 0.012)),
            new Theme("Evasion", "minecraft:rabbit_foot", stats("evasion", 0.018, "movement_speed", 0.008)),
            new Theme("Needle Throw", "minecraft:snowball", stats("throw_damage", 0.05, "attack_speed", 0.012)),
            new Theme("Nightblade", "minecraft:amethyst_shard", stats("crit_damage", 0.055, "melee_damage", 0.014)),
            new Theme("Execution", "minecraft:iron_axe", stats("execute_damage", 0.05, "boss_damage", 0.012)),
            new Theme("Shadow Luck", "minecraft:amethyst_shard", stats("luck", 0.35, "evasion", 0.01)),
            new Theme("Blood Step", "minecraft:redstone", stats("life_steal", 0.008, "movement_speed", 0.008)),
            new Theme("Piercing Silence", "minecraft:crossbow", stats("pierce_damage", 0.035, "backstab_damage", 0.025)),
            new Theme("Glass Edge", "minecraft:glass", stats("all_damage", 0.025, "max_health", 0.8))
    );

    private static final Map<String, PassiveSpec[]> PASSIVE_SPECS = Map.of(
            "warrior", new PassiveSpec[] {
                    p("Last Stand", "Below 5% health, absorbs a fatal burst, blasts nearby enemies, and grants emergency buffs. Cooldown: 120s.", "shield", 14), p("Siege Guardian", "Gains health for each living recruit. While the main gate stands, gains strength and speed. Enemy recruit hits can stun.", "hammer", 8), p("Blood Oath", "Critical melee hits restore 1% of the damage dealt.", "blood", 10), p("Guardian Wall", "Permanently increases your total armor and armor toughness by 25%.", "shield", 12),
                    p("Aldous", "SPECIAL SKILL: Cannot be unequipped. All outgoing damage starts at -90%; kills build Damage Stack, and every 6th melee hit releases it. Burst kills grant 3 stacks.", "fist", 6), p("Dragonsteel Hide", "Fire, poison, and spell damage are reduced by 50% and refresh fire resistance.", "fire", 8), p("Banner Rally", "Every kill refreshes nearby players and Defender recruits with strength, regeneration, and speed. Connection: empowers Banner of Last War.", "banner", 8), p("Banner of Last War", "Standing jump critical melee hits raise a 25s royal war banner. Defender recruits in a 30x30 area gain Resistance III, Strength II, and Regeneration I while enemies inside are slowed and weakened. Connection: with Banner Rally, the banner also rallies nearby players, grants recruits extra absorption/speed, and burns enemies. Cooldown: 75s after the banner fades.", "banner", 12), p("Warden's Revenge", "After taking 10 hits without striking back, your next attack deals +300% damage.", "axe", 8),
                    p("Shield Counter", "Any incoming damage has an 8% chance to be fully nullified.", "shield", 8), p("Colossus Grip", "Attack speed is 75% slower, but hits have a 20% chance to deal +676% damage.", "sword", 8), p("Crownbreaker", "Deals +35% damage to enemy recruits and +100% to commander recruits.", "crown", 6), p("Oathbound Recovery", "Kills have a 20% chance to trigger Regeneration I for 2 seconds.", "heart", 8),
                    p("Cavalier Rush", "Sprinting or mounted melee hits knock enemies back hard and deal +50% damage.", "boot", 8), p("Trollhide Surge", "All healing is slower, but incoming damage is reduced by 40% and knockback resistance rises.", "heart", 6), p("Paladin Vow", "Deals +50% damage to undead and grants Speed I during the day.", "holy", 8), p("War Cry", "Below 75% health, melee hits have a 25% chance to knock back enemies in front and grant Strength II.", "shout", 6),
                    p("King's Anchor", "Defender recruits within 5 blocks gain Strength II, Speed I, and Resistance I. While anchoring recruits, you suffer Slowness II. Connection: with King's Favourite within 12 blocks of the Defender King, becomes Royal Formation: stronger recruit buffs plus a burning slowing aura.", "banner", 8), p("Shield Crush", "Blocking with any shield-like item blasts the attacker back, stuns for 2 seconds, and returns thorn damage. Connection: with Fire Giant, the crush burns harder, hits harder, and knocks farther.", "shield", 6), p("Golem Heart", "Armor rises by 120% and max health by 40%, but damage falls by 75% and attack speed by 50%. Each hit stacks slowing weight. Connection: empowers Golem Slam, Golem's Vow, and Mountain Blood.", "heart", 10), p("Golem Slam", "Every 10th melee hit slams a 3x3 area upward. Connection: with Golem Heart, it triggers every 2 hits in a 4x4 area.", "hammer", 8),
                    p("Blazing Lion", "Every 5th melee hit against enemies below 50% health launches a burning lion roar 12 blocks forward in a wide 3-block flame path. Connection: with Fire Giant, the lion grows wider/longer and leaves a 5s fire trail that burns enemies within 2 blocks. Cooldown: 10s.", "fire", 10), p("Fire Giant", "Permanent Slowness II and Fire Resistance. Max health rises by 40%, damage falls by 30%. Connection: Shield Crush burns harder and Blazing Lion leaves a damaging 5s giant flame trail.", "fire", 8),
                    p("Golem's Vow", "Every 3rd melee hit starts a higher gravity slam. Without Golem Heart, pulls enemies within 5 blocks for 5s then crashes down for 200% damage. Connection: with Golem Heart, draws a huge 20x20 star gravity field for 8s, then slams for 500% damage with a massive knockback blast. Cooldown: 90s.", "star", 8), p("Mountain Blood", "While standing still, incoming hits build +5% armor per hit up to +300%. Manual movement input resets the armor; knockback, falling, or jumping will not. If no enemy hits you for 5s, the armor fades. Connection: with Golem Heart, stacks build faster and every 5 stacks releases a shockwave. Cooldown to restart: 60s.", "heart", 8), p("Heaven Splitter", "Every 2nd melee hit leaps into a 5x22 forward cleave that travels slowly, knocks enemies upward, and deals 600% damage. Connection: with Blade Colossus swords active, a huge visible colossus sword flies along the cleave for extra damage. Cooldown: 90s.", "sword", 14), p("Castle Rook", "Standing jump critical melee hits summon an 8-wide, 6-high moving castle wall in front of you. It marches 20 blocks, pushing, stunning, and damaging enemies it crushes. Connection: with Golem Heart, Castle Rook becomes twin 5x7 walls that travel 60 blocks. Connection: with Kingdom Emperor, the wall gains gold accents, travels 40 blocks, moves faster, and hits harder. Cooldown: 50s.", "shield", 8), p("Kingdom Emperor", "Standing jump critical melee hits summon a 30s Artificial Echo kingdom battalion: 24 sword knights, 12 archers, and 3 giant Kingdom's Wardens. These are controlled combat projections, not true living entities; they stomp, leave cracked tracks, and hunt PVE enemies in an 80x80 battlefield. Cannot be equipped with Golem Heart or Fire Giant. Connection: empowers Castle Rook into a faster golden royal wall. Cooldown: 60s.", "crown", 14),
                    p("Kingbreaker Duel", "Melee hits against commanders, bosses, or 40+ health targets create a 15s duel arena. Inside it, you deal +300% to the duel target while outside enemies are repelled. Cooldown: 60s.", "crown", 6), p("Blade Colossus", "Sword kills forge 5 Artificial Echo weapon projections behind you only while ready. These are visible sword constructs, not true living entities. At 5 swords, your next melee hit launches them for the stored sword damage total x8. Connection: active swords empower Heaven Splitter with a huge visible sword projectile along the cleave. Cooldown: 45s.", "sword", 10), p("King's Favourite", "Within 12 blocks of the Defender King, gain Resistance III, Speed II, Strength I, Regeneration I, and a burning orange aura. Connection: with King's Anchor and nearby recruits, activates Royal Formation.", "crown", 6), p("Ice Field", "Sneak critical melee hits open a 15s 60x60 luxury frozen field. The ground visually freezes, enemies are trapped in frost, ice spike clusters erupt, and every melee hit explodes with ice while the field lasts. Cannot be equipped with Hell. Cooldown: 165s.", "ice", 18), p("Hell", "Sneak critical melee hits open a 15s 68x68 volcanic hell field. The ground becomes burning terrain, eruptions blast enemies upward, and your melee hits explode with fire. Connection: Fire Giant is empowered inside the field. Cannot be equipped with Ice Field. Cooldown: 180s.", "fire", 22),
                    p("Frost Monarch", "Dropping below 35% HP awakens a 15s ice monarch aura. Lower HP grants more armor, all melee hits fire ice shard cones, and every 6th hit imprisons the enemy in frost before it explodes. Cooldown: 60s.", "ice", 14), p("General Quake", "SECRET TECHNIQUE: While holding General Great Sword, every 5th melee hit opens a 10s earthquake field that slows and damages enemies within 6 blocks. Cooldown: 45s.", "hammer", 12),
                    p("Musou no Hitotachi", "SECRET TECHNIQUE: While holding Engulfing Lightning, every 5th melee hit ascends for 5 seconds, freezes the target, and forms a giant Artificial Echo pike visual before dropping a final storm cut. The pike is a weapon projection, not a living entity. Cooldown: 150s.", "lightning", 14)
            },
            "archer", new PassiveSpec[] {
                    p("Supershot", "Every sixth projectile deals huge damage.", "bow", 12), p("Bodkin Pierce", "Arrows deal 30% extra damage against armored targets.", "pierce", 8), p("Hunter's Mark", "First hit marks a fresh target once; marked prey keeps taking extra damage.", "eye", 6), p("Volley Rhythm", "Every fourth arrow calls eight 4x4 falling volley waves above the target.", "bow", 10),
                    p("Windstring", "Arrow hits stack +2% movement speed for 8 seconds, capped at +500%. The buff resets if you stop landing arrows for 8 seconds.", "boot", 8), p("Falcon Focus", "Far shots gain crit chance and clearer impact.", "eye"), p("Dragonpiercer", "Projectiles punish bosses, flying enemies, and enemies 4+ blocks above you.", "fire", 6), p("Trapper's Snare", "Thrown tools and arrows briefly slow enemies.", "snare", 6),
                    p("Skirmisher Step", "When hit, 35% chance to blink sideways, cancel the hit, and gain speed.", "boot", 6), p("Stormbow Charge", "Arrows have an 8% chance to call lightning and deal storm damage.", "lightning", 10), p("Needle Rain", "Critical arrows can trigger a clear follow-up hit.", "pierce", 6), p("Longshot Discipline", "Arrow damage scales harder with distance and announces far impacts. Connection: with Sniper, far sniper bonus is doubled into Railshot Discipline; with Constellation Hunt, linked marks receive 1.5x longshot echo damage.", "bow", 10),
                    p("Thrower's Flourish", "Thrown weapons can echo for a second hit; thrown kills grant a random short buff.", "throw", 6), p("Clean Kill", "Low-health targets have a 10% chance to be instantly executed.", "star", 6), p("Arrow Economy", "Shots have a 30% chance to refund an arrow.", "leaf", 6), p("Predator Calm", "Standing still makes critical arrows deal 50% more damage.", "eye", 6),
                    p("Magic Archer", "Every 4th arrow becomes a bright magic arrow that pierces up to 8 enemies and bursts mana around each pierced hit, damaging and pushing nearby enemies. Connection: with Ricochet Shot, magic arrows force a bright ricochet chain after impact.", "mana", 10), p("Ricochet Shot", "Arrow hits have a 75% chance to bounce to the nearest enemy for 60% damage, and can keep bouncing. Connection: Magic Archer arrows trigger a stronger ricochet chain.", "bow", 8), p("Scatter Finish", "Bow kills burst into 8 low-damage arrows around the target. Connection: if Arrow Domain is active, Scatter Finish adds one extra domain-fed burst, but generated arrows cannot open new domains to prevent lag loops.", "star", 12), p("Sniper", "Arrows deal no damage below 10 blocks. Beyond 10 blocks, each extra block adds +30% arrow damage. Connection: with Longshot Discipline, far shots become Railshot Discipline: sonic beam visual/sound and doubled sniper distance bonus.", "eye", 8),
                    p("Fire Work Show", "Every 8th arrow lifts the target for 8 seconds while 44 fast firework blasts strike from every direction, then drops them down. Connection: with Heavenly Pin, pinned targets become firework lock-on centers. Cooldown: 60s.", "star", 8), p("Constellation Hunt", "When ready, arrow hits mark 3 different enemies within 10s. If completed, living marks link with moving star-lines and damage to one echoes to all. Connection: Longshot hits against linked targets send 1.5x longshot echo damage through the constellation. Cooldown: 15s.", "star", 10),
                    p("Arrow Domain", "Bow kills open a visible 15s forward-facing arrow domain at the victim's death spot. Arrows passing through split into 3 projectiles. Connection: Scatter Finish gains one extra domain burst while active; generated arrows cannot open new domains/scatters to prevent lag loops. Cooldown: 45s.", "bow", 8), p("Heavenly Pin", "Arrow hits call a pillar of light that pins the target and rains vertical arrows within 4 blocks until the pinned target dies. Connection: with Fire Work Show, the pin fires lock-on fireworks. Cooldown: 45s.", "holy", 8),
                    p("Royal Formation", "Every 7th bow hit marks a royal target for 15s and summons 12 Artificial Echo royal archers behind you. These are controlled archer projections, not true living entities. Every 2s they fire sky volleys; if the target dies, the formation retargets a new PVE enemy until the duration ends. Cooldown: 60s.", "crown", 12),
                    p("Arrow Cloud", "Shoot an arrow while looking straight up to slowly form a fake-block storm cloud 10 blocks above you. After 4s it rolls 40 blocks forward, raining arrows and occasional lightning with cracked impact floors, then fades safely. Cooldown: 60s.", "storm", 10)
            },
            "mage", new PassiveSpec[] {
                    p("Pyroclast Overload", "Fire spell damage starts a 10-link fire chain through enemies within 2 blocks. Connection: with Solar Eclipse during day, becomes Solar Pyroclast with longer chains and stronger burns. Cooldown: 90s.", "fire", 8), p("Cryo Lock", "Ice spell damage applies Slowness III for 30 seconds. Connection: with Chrono Reversal, becomes Time Frost with heavier slow and rewind frost. Cooldown: 45s.", "ice", 6), p("Storm Conduit", "Lightning spell damage chains shock up to 5 enemies within 2 blocks and stuns each for 6 seconds. Connection: while Spellguard is active, reflected hits chain lightning back. Cooldown: 100s.", "lightning", 12), p("Blood Pact", "Blood spell damage lifesteals, applies stacking bleed, and inflicts Blood Pact Debuff: -8 HP and -25% defense. Connection: with Abyssal Bargain, lifesteal and blood damage grow but self exposure worsens. Cooldown: 30s.", "blood", 8),
                    p("Holy Pulse", "Every second holy spell knocks back nearby undead, burns them, and grants Regeneration for 1 second. Connection: with Radiant Ward, the ward becomes a holy barrier that heals allies and burns undead.", "holy", 6), p("Void Echo", "Ender magic kills echo 125% of the killing spell damage to enemies within 3 blocks. Connection: with Night Witch at night, echo chains again through nearby enemies.", "void", 12), p("Rooted Mana", "Nature magic kills restore 10 mana.", "leaf", 6), p("Evoker's Return", "Evocation kills reduce that spell's active cooldown by 75%.", "star", 6),
                    p("Arcane Surge", "Taking magic damage stores +5% next spell damage, normal damage stores +1%. Shows NEXT MAGIC READY while stored. Release cooldown: 10s.", "mana", 8), p("Mana Well", "When mana drops low, instantly refills to full. Cooldown: 90s.", "mana", 10), p("Spellguard", "Iron's Spells magic damage grants 75% magic resistance for 12s and reflects projectiles. Connection: with Storm Conduit, reflected magic/projectiles spark chain lightning. Cooldown: 60s.", "shield", 8), p("Quick Chant", "Cast time is 50% faster, but Quick Chant Memory Debuff gives permanent Slowness I and -10% max health.", "scroll", 8),
                    p("Elemental Roulette", "Changing spell element from your previous cast empowers your next magic damage by 25% and shows NEXT MAGIC READY.", "star", 8), p("Meteor Memory", "Fire, ender, or nature kills empower your next spell by 100% and show NEXT MAGIC READY. Cooldown: 30s.", "fire"), p("Abyssal Bargain", "Receive more damage and lose 45% max health, but all elemental magic damage is boosted by 50% and Slowness I is applied. Connection: empowers Blood Pact but adds self exposure.", "void", 10), p("Radiant Ward", "Spells costing over 300 mana create a 30s magic sphere that pushes enemies out. Connection: with Holy Pulse, becomes Radiant Holy Ward that heals allies and burns undead. Cooldown: 120s.", "holy", 8),
                    p("Chrono Reversal", "Below 10% health, rewinds yourself, nearby players, and PVE enemies to their position and health from 30 seconds ago. Connection: with Cryo Lock, rewound enemies suffer Time Frost. Cooldown: 60s.", "clock", 10), p("Night Witch", "At night, ender magic damage rises by 350% while you glow. During the day, ender magic falls by 75% and other magic falls by 15%. Connection: empowers Void Echo at night.", "void", 8),
                    p("Solar Eclipse", "Day empowers holy and fire magic by 100% while all other magic falls by 100%. Night empowers ender and blood magic by 100% while all other magic falls by 100%. Connection: daytime Pyroclast Overload becomes Solar Pyroclast.", "holy", 8), p("Mana Implosion", "When mana hits 0, releases an arcane blast that pushes enemies away and refills 25% max mana. Cooldown: 30s.", "mana", 6), p("Unlawful Art", "Max mana becomes 3000 and mana regen becomes extreme. All magic damage falls 80%, but cast speed is 90% faster.", "void", 14),
                    p("Phoenix Master", "Casting fire magic 10 times in a row awakens a huge blazing phoenix. It dives at extreme speed, detonates in a 20x20 main impact for 1500% of your last fire spell damage, scorches a 28x28 field, and burns/knocks enemies out to 32x32. Cooldown: 75s.", "fire", 18),
                    p("Dire Wolf", "Casting lightning magic 10 times in a row awakens a huge thunder dire wolf. It pounces into a 20x20 lightning impact for 1500% of your last lightning spell damage, leaves a 28x28 electric scar, and chains lightning from struck enemies to nearby targets. Cooldown: 75s.", "lightning", 18),
                    p("Frost Leviathan", "Casting ice magic 10 times in a row awakens a colossal ice leviathan from below. It erupts in a 22x22 freeze impact for 1200% of your last ice spell damage, leaves a 32x32 frozen scar, and opens a 12s damaging frost field. Cooldown: 75s.", "ice", 18),
                    p("Crimson Seraph", "Casting blood magic 10 times in a row opens crimson wings above the field. The seraph crashes into a 20x20 blood impact for 1200% of your last blood spell damage, lifesteals from every victim, inflicts Wither II for 12s, and leaves a 28x28 blood scar. Cooldown: 75s.", "blood", 18),
                    p("Solar Archangel", "Casting holy magic 10 times in a row calls a rising spear of light. It dives into a 20x20 holy impact for 1800% of your last holy spell damage plus healing bonus scaling, heals allies, burns undead, and leaves a 9s holy field. Cooldown: 75s.", "holy", 18),
                    p("Void Reaper", "Casting ender magic 10 times in a row opens a void rift and manifests a reaper halberd. It pulls enemies from a 40x40 area for 6s, then detonates in a 20x20 impact for 1200% of your last ender spell damage and leaves a 28x28 void scar. Cooldown: 75s.", "void", 18),
                    p("Worldroot Titan", "Casting nature magic 10 times in a row grows a towering worldroot titan. It roots enemies in a 24x24 area for 6s, then releases them with a 1800% last nature spell damage root burst. Cooldown: 75s.", "leaf", 18),
                    p("Royal Evoker Court", "Casting evocation magic 10 times in a row opens an arcane throne court. It forms without attacking, detonates for 1800% of your last evocation spell damage in a 20x20 impact, then leaves an 8s court arena that erupts fang bursts every 0.5s. Cooldown: 75s.", "star", 18),
                    p("Ocean Emperor", "Casting aqua magic 10 times in a row summons a massive ocean serpent. It floods the target zone, crashes as a royal wave, pulls enemies inward, and deals 2000% of your last aqua spell damage in an 18x18 impact. Cooldown: 75s.", "aqua", 18),
                    p("Sculk Moon Horror", "Casting eldritch magic 10 times in a row opens a sculk moon eye for 15s. It fires sonic beams for 1000% of your last eldritch spell damage, leaving sculk impact scars that slow and wither enemies. Cooldown: 75s.", "void", 18),
                    p("Abyss Kraken", "Casting abyssal magic 10 times in a row raises a dark-water kraken. Giant tentacles slap enemies while forming, then detonate in a 20x20 abyss impact for 2500% of your last abyssal spell damage. Cooldown: 75s.", "aqua", 18),
                    p("Orbital Cannon", "Casting technomancy magic 10 times in a row deploys a huge orbital core. It locks targets with laser barrages, then drops into a 20x20 impact for 3500% of your last technomancy spell damage and leaves an 8s electric field. Cooldown: 75s.", "mana", 18),
                    p("Grimoire Aegis", "Standing jump critical melee hits summon 3 spinning enchanted bookshelves for 30s. Enemies that approach the orbit trigger explosive knockback blasts. Cooldown: 75s.", "scroll", 10),
                    p("Grand Archivum", "Standing jump critical melee hits open a 60x60 abandoned arcane library for 30s. While inside, your magic damage becomes 300% total and mana regen is 100% faster. Cooldown: 120s.", "scroll", 20)
            },
            "rogue", new PassiveSpec[] {
                    p("Venom Edge", "Melee and thrown hits poison enemies with clear toxic impact. Connection: with True Assassin, bleed and poison merge into Black Venom.", "poison", 8), p("Shadow Step", "Adds +50% evasion. Evasion fully dodges, blinks sideways, and leaves shadow particles.", "boot", 6), p("Tiger Claw", "Finishing an enemy slashes a 2-block area for 75% of the finisher damage. Connection: with Thunder Bite, claw slashes call lightning on the claw targets.", "axe", 8), p("Backstab Ambush", "Back attacks deal triple damage and slow the target.", "dagger", 8),
                    p("Smoke Veil", "Below 20% health, drops a large smoke zone, blinds and slows enemies, then grants invisibility, Speed IV, and Jump Boost IV for 25s. Cooldown: 120s.", "smoke", 8), p("Cutpurse Luck", "Kills build permanent Special Luck, +1% per kill up to +300%, increasing looting tier.", "coin", 8), p("Nightblade Rhythm", "Every 5th melee hit stuns, applies Death stacks and Wither I; 10 Death stacks instantly kill.", "skull", 8), p("Silent Needle", "Thrown weapons apply poison three times stronger than Venom Edge.", "throw", 8),
                    p("Glass Cannon", "Deals +200% damage and gains +45% attack speed, but max health is reduced by 65%.", "dagger", 8), p("Lotus Recovery", "Poisoned enemy kills restore 1.5 HP.", "leaf", 6), p("Saboteur's Mark", "Marks PVE/siege enemies only. Marked non-siege targets take +600% damage; siege targets become vulnerable. Cooldown starts for 20s after the marked target dies.", "snare", 8), p("Specter Recall", "Below 10% health, recalls to the Defender King with beacon visuals. Cooldown: 180s.", "void", 8),
                    p("Moonlit Crit", "Night or darkness grants +50% crit rate and crit damage that grows deeper into the night.", "star", 8), p("Poison Bloom", "Poisoned targets can spread a small cloud.", "poison"), p("Final Whisper", "Against targets below 50% health, charges, dashes forward, slashes for +800% damage, and heavily slows for 10s. Connection: Dazzling Cut against low-health targets becomes Dazzling Whisper. Cooldown: 60s.", "skull", 10), p("Evasive Dodge", "Incoming projectiles are dodged with a blink every 5 seconds.", "boot", 10),
                    p("Kill All At Once", "Hitting an enemy below 20% health starts an invisible 33-blink Ougi chain within 8 blocks, each slash dealing 200% of the first hit. Blink timing is 0.2s dash into 0.1s slash. It can re-hit the same enemy if alone, or jump randomly between nearby enemies. Connection: with Afterimage Massacre, surviving enemies are hunted by afterimages when the chain ends. Cooldown: 45s.", "skull", 14), p("Executor", "Sneak-hit enemies below 20% health for +950% damage. If it fails to kill, suffer a harsh punish. Connection: executing a Kill Contract target grants stronger rewards. Cooldown: 30s.", "axe", 12), p("True Assassin", "Always invisible. Dual-wield weapons grant +70% attack speed, but damage falls 65%, max health falls 35%, and hits can bleed. Connection: with Venom Edge, bleed becomes Black Venom.", "dagger", 10),
                    p("Pirate Armada", "SECRET TECHNIQUE: While holding Pirate Commander Cutlass, every 5th melee hit marks the target for 12 cannon bursts that hit enemies within 4 blocks. Cooldown: 60s.", "cannon", 12), p("Pirate's Graveyard", "Sneak critical melee hits raise a 30s 70x70 cursed field. Enemies inside suffer slow, weakness, blindness, and poison while Artificial Echo undead pirates attack: swordsmen, archers, captain squads, and giant skeleton pirates. These are cursed combat projections, not true living entities. After 10s, an undead ship fires heavy cannon barrages into the field. Cooldown: 240s.", "cannon", 30), p("Afterimage Massacre", "After any successful evade, summons 6 player-headed Artificial Echo afterimages for 10s. These are shadow projections, not true living entities. Each hunts enemies and slashes once per second with a small area slash. Connection: empowers Kill All At Once and Shadow Theatre. Cooldown: 45s.", "skull", 8), p("Kill Contract", "When ready and PVE enemies exist, marks a random PVEEnemy. Killing the contract target resets active passive cooldowns. Connection: Executor kills grant stronger contract rewards. Cooldown: 60s.", "skull", 8),
                    p("Dazzling Cut", "Sneak-hit to blink 24 blocks forward. Enemies within 2 blocks of the path are stunned, slashed for 700% damage, and blasted away. Connection: with Final Whisper, low-health targets trigger Dazzling Whisper; with Thunder Bite, every enemy cut by the dash is struck by chain thunder. Cooldown: 45s.", "dagger", 10), p("Thorned Rose", "After its cooldown is ready, every 9th melee hit performs 3 visible triangle blink-slashes: base 9 blocks, side slashes 9 blocks, each slash deals 300% weapon damage plus 30% enemy max health to enemies inside, leaves a fading cherry-petal triangle mark, then returns you to the cast position. Cooldown: 25s.", "dagger", 10),
                    p("Shadow Theatre", "Below 20% HP, opens an 18s 15x15 smoke stage, blinds/slows enemies, grants invisibility, Speed III, Strength III, and swaps with Artificial Echo clones when hit. These smoke doubles are projections, not true living entities. Connection: with Afterimage Massacre, the stage spawns more clones and can launch afterimage attacks. Cooldown: 90s.", "smoke", 12),
                    p("Time Freeze", "Sneak critical melee hits stop nearby PVE enemies for 15s. Rogue can move and strike during stopped time; damage is stored and dumped when time resumes. Cooldown: 75s.", "clock", 12),
                    p("Ninjutsu", "Standing jump critical melee hits release smoke and summon 4 gear-copying Artificial Echo shinobi for 20s. These are controlled shadow projections, not true living entities. They blink, chase enemies, sweep-slash with your weapon strength, and apply stacking bleed. Cooldown: 45s.", "smoke", 12),
                    p("Mirror Self", "Sneak-hit a PVE enemy to summon a true living 30s mimic entity, not an Artificial Echo. It copies your skin, armor, weapon, dialogue presence, upgraded attributes, and clone-compatible rogue techniques: Venom Edge, True Assassin, Backstab Ambush, Moonlit Crit, Glass Cannon, Tiger Claw, Thunder Bite, Shadow Step, Smoke Veil, Nightblade Rhythm, Silent Needle, Lotus Recovery, Saboteur's Mark, Specter Recall, Poison Bloom, Final Whisper, Evasive Dodge, Kill All At Once, Executor, Pirate Armada, Afterimage Massacre, Dazzling Cut, Thorned Rose, and Ninjutsu. It uses full mirrored attack damage and casts a ready copied skill about every 8s. Cooldown: 75s. Using this technique may awaken a devastating consequence: when the mirror fades, there is a 5% chance it returns as Rebel Self, a hostile reflection with 2x your health that hunts players until destroyed.", "player", 10),
                    p("Thunder Bite", "Every 5th melee hit against enemies below 50% health releases a thunder bite for +500% damage and lightning. Connection: Tiger Claw calls lightning on claw targets; Dazzling Cut chains lightning through every enemy in its path. Cooldown: 30s.", "lightning", 10)
            }
    );

    static {
        LinkedHashMap<String, SkillNode> nodes = new LinkedHashMap<>();
        LinkedHashMap<String, SkillPassive> passives = new LinkedHashMap<>();
        generatePath(nodes, passives, "warrior", WARRIOR);
        generatePath(nodes, passives, "archer", ARCHER);
        generatePath(nodes, passives, "mage", MAGE);
        generatePath(nodes, passives, "rogue", ROGUE);
        CreatureSkills.tree(nodes, passives);
        NODES = Collections.unmodifiableMap(nodes);
        PASSIVES = Collections.unmodifiableMap(passives);
    }

    private SkillTreeDefinitions() {}

    public static Optional<SkillNode> node(String id) { return Optional.ofNullable(NODES.get(id)); }
    public static final String SHIELD_RELAY = "warrior_shield_relay_passive";
    public static final String RIFT_CONVERGENCE = "mage_rift_convergence_passive";
    public static final String SPELL_IMBUE = "mage_spell_imbue_passive";

    public static boolean isSiegeAbility(String id) {
        return SHIELD_RELAY.equals(id) || RIFT_CONVERGENCE.equals(id) || SPELL_IMBUE.equals(id);
    }

    public static boolean isManualAbility(String id) {
        return SHIELD_RELAY.equals(id) || RIFT_CONVERGENCE.equals(id);
    }

    public static Optional<SkillPassive> passive(String id) { return Optional.ofNullable(PASSIVES.get(id)); }
    public static boolean isPassiveNode(String id) { return PASSIVES.containsKey(id); }
    public static boolean isSecretPassiveNode(String id) {
        return "warrior_general_quake_passive".equals(id)
                || "warrior_musou_no_hitotachi_passive".equals(id)
                || "rogue_pirate_armada_passive".equals(id);
    }
    public static List<SkillNode> forPath(String path) { return nodesForPath(path); }
    public static List<SkillNode> nodesForPath(String path) {
        String clean = cleanPath(path);
        return NODES.values().stream().filter(n -> n.path().equals(clean)).toList();
    }

    public static List<SkillPassive> passivesForPath(String path) {
        String clean = cleanPath(path);
        return PASSIVES.values().stream().filter(p -> p.path().equals(clean)).toList();
    }

    public static Map<String, Double> totalStats(String path, Iterable<String> unlocked) {
        String clean = cleanPath(path);
        Map<String, Double> totals = new LinkedHashMap<>();
        for (String id : unlocked) {
            SkillNode node = NODES.get(id);
            if (node == null || !node.path().equals(clean)) continue;
            node.stats().forEach((key, value) -> {
                if (Math.abs(value) > 0.00001D) totals.merge(key, value, Double::sum);
            });
        }
        return totals;
    }

    public static Map<String, Double> tierBonus(String path, String tier, String classId) {
        String clean = cleanPath(path);
        String cleanTier = tier == null ? "D" : tier.trim().toUpperCase(Locale.ROOT);
        Map<String, Double> stats = new LinkedHashMap<>();
        if ("D".equals(cleanTier) || clean.isBlank()) {
            return stats;
        }
        switch (clean) {
            case "warrior" -> {
                switch (cleanTier) {
                    case "C" -> put(stats, "max_health_percent", 0.15D, "melee_damage", 0.15D, "all_damage", 0.05D, "attack_speed", 0.05D, "life_steal", 0.05D);
                    case "B" -> put(stats, "max_health_percent", 0.20D, "melee_damage", 0.20D, "all_damage", 0.10D, "attack_speed", 0.15D, "life_steal", 0.10D);
                    case "A" -> put(stats, "max_health_percent", 0.35D, "melee_damage", 0.25D, "all_damage", 0.15D, "attack_speed", 0.20D, "life_steal", 0.15D);
                    case "S" -> put(stats, "max_health_percent", 0.40D, "melee_damage", 0.30D, "all_damage", 0.20D, "attack_speed", 0.30D, "life_steal", 0.25D);
                    case "SS" -> put(stats, "max_health_percent", 0.55D, "melee_damage", 0.40D, "all_damage", 0.25D, "attack_speed", 0.50D, "life_steal", 0.30D);
                    default -> { }
                }
            }
            case "archer" -> {
                switch (cleanTier) {
                    case "C" -> put(stats, "projectile_damage", 0.15D, "melee_damage", 0.10D, "attack_speed", 0.10D, "throw_damage", 0.10D, "movement_speed", 0.10D, "max_health_percent", 0.05D);
                    case "B" -> put(stats, "projectile_damage", 0.20D, "melee_damage", 0.15D, "attack_speed", 0.20D, "throw_damage", 0.20D, "movement_speed", 0.15D, "max_health_percent", 0.10D);
                    case "A" -> put(stats, "projectile_damage", 0.25D, "melee_damage", 0.20D, "attack_speed", 0.30D, "throw_damage", 0.30D, "movement_speed", 0.25D, "max_health_percent", 0.15D);
                    case "S" -> put(stats, "projectile_damage", 0.30D, "melee_damage", 0.25D, "attack_speed", 0.40D, "throw_damage", 0.40D, "movement_speed", 0.35D, "max_health_percent", 0.20D);
                    case "SS" -> put(stats, "projectile_damage", 0.50D, "melee_damage", 0.35D, "attack_speed", 0.50D, "throw_damage", 0.60D, "movement_speed", 0.55D, "max_health_percent", 0.25D);
                    default -> { }
                }
            }
            case "rogue" -> {
                switch (cleanTier) {
                    case "C" -> put(stats, "crit_damage", 0.15D, "crit_chance", 0.08D, "bleed_chance", 0.10D, "melee_damage", 0.15D, "attack_speed", 0.10D);
                    case "B" -> put(stats, "crit_damage", 0.25D, "crit_chance", 0.15D, "bleed_chance", 0.15D, "melee_damage", 0.20D, "attack_speed", 0.15D);
                    case "A" -> put(stats, "crit_damage", 0.35D, "crit_chance", 0.20D, "bleed_chance", 0.20D, "melee_damage", 0.25D, "attack_speed", 0.20D);
                    case "S" -> put(stats, "crit_damage", 0.50D, "crit_chance", 0.35D, "bleed_chance", 0.30D, "melee_damage", 0.30D, "attack_speed", 0.30D);
                    case "SS" -> put(stats, "crit_damage", 0.80D, "crit_chance", 0.50D, "bleed_chance", 0.40D, "melee_damage", 0.40D, "attack_speed", 0.40D);
                    default -> { }
                }
            }
            case "mage" -> {
                switch (cleanTier) {
                    case "C" -> put(stats, "spell_power", 0.05D, "max_mana", 30.0D, "mana_regen_speed", 0.10D, "mana_efficiency", 0.05D, "spell_resist", 0.05D);
                    case "B" -> put(stats, "spell_power", 0.10D, "max_mana", 50.0D, "mana_regen_speed", 0.15D, "mana_efficiency", 0.10D, "spell_resist", 0.10D);
                    case "A" -> put(stats, "spell_power", 0.18D, "max_mana", 80.0D, "mana_regen_speed", 0.15D, "mana_efficiency", 0.10D, "spell_resist", 0.15D);
                    case "S" -> put(stats, "spell_power", 0.25D, "max_mana", 100.0D, "mana_regen_speed", 0.20D, "mana_efficiency", 0.20D, "spell_resist", 0.20D);
                    case "SS" -> {
                        put(stats, "spell_power", 0.30D, "max_mana", 200.0D, "mana_regen_speed", 0.30D, "mana_efficiency", 0.30D, "spell_resist", 0.30D);
                        addElementSpecial(stats, mageElement(classId));
                    }
                    default -> { }
                }
            }
            default -> { }
        }
        return stats;
    }

    private static void addElementSpecial(Map<String, Double> stats, String element) {
        if (element.isBlank()) {
            return;
        }
        String powerKey = switch (element) {
            case "fire" -> "fire_spell_power";
            case "ice" -> "ice_spell_power";
            case "lightning" -> "lightning_spell_power";
            case "blood" -> "blood_spell_power";
            case "holy" -> "holy_spell_power";
            case "ender" -> "ender_spell_power";
            case "nature" -> "nature_spell_power";
            case "evocation" -> "evocation_spell_power";
            case "aqua" -> "aqua_spell_power";
            case "eldritch" -> "eldritch_spell_power";
            case "abyssal" -> "abyssal_spell_power";
            case "technomancy" -> "technomancy_spell_power";
            default -> "";
        };
        String resistKey = switch (element) {
            case "fire" -> "fire_magic_resist";
            case "ice" -> "ice_magic_resist";
            case "lightning" -> "lightning_magic_resist";
            case "blood" -> "blood_magic_resist";
            case "holy" -> "holy_magic_resist";
            case "ender" -> "ender_magic_resist";
            case "nature" -> "nature_magic_resist";
            case "evocation" -> "evocation_magic_resist";
            case "aqua" -> "aqua_magic_resist";
            case "eldritch" -> "eldritch_magic_resist";
            case "abyssal" -> "abyssal_magic_resist";
            case "technomancy" -> "technomancy_magic_resist";
            default -> "";
        };
        if (!powerKey.isBlank()) stats.merge(powerKey, 0.60D, Double::sum);
        if (!resistKey.isBlank()) stats.merge(resistKey, 0.30D, Double::sum);
    }

    public static String mageElement(String classId) {
        String id = classId == null ? "" : classId.toLowerCase(Locale.ROOT);
        if (id.contains("fire") || id.contains("ember") || id.contains("infernal") || id.contains("pyro") || id.contains("flame")) return "fire";
        if (id.contains("ice") || id.contains("frost") || id.contains("glacial") || id.contains("permafrost") || id.contains("cryo")) return "ice";
        if (id.contains("lightning") || id.contains("thunder") || id.contains("storm") || id.contains("ceraunus") || id.contains("spark")) return "lightning";
        if (id.contains("blood") || id.contains("crimson") || id.contains("sanguine") || id.contains("cursed_blood")) return "blood";
        if (id.contains("holy") || id.contains("dawn") || id.contains("solar") || id.contains("guardian_gospel") || id.contains("sanctifier")) return "holy";
        if (id.contains("void") || id.contains("ender") || id.contains("eclipse") || id.contains("reaper") || id.contains("corruption")) return "ender";
        if (id.contains("nature") || id.contains("verdant") || id.contains("worldroot") || id.contains("overgrowth") || id.contains("wildroot") || id.contains("vine") || id.contains("sprout")) return "nature";
        if (id.contains("evocation") || id.contains("evoker") || id.contains("invoker") || id.contains("canon") || id.contains("fang") || id.contains("courtier") || id.contains("phantom")) return "evocation";
        if (id.contains("aqua") || id.contains("tide") || id.contains("ocean") || id.contains("water") || id.contains("hydro") || id.contains("leviathan")) return "aqua";
        if (id.contains("eldritch") || id.contains("starless") || id.contains("sculk") || id.contains("horror") || id.contains("omenlord") || id.contains("gambit") || id.contains("warlock")) return "eldritch";
        if (id.contains("abyss") || id.contains("kraken")) return "abyssal";
        if (id.contains("techno") || id.contains("axiomatic") || id.contains("ceranium") || id.contains("exo") || id.contains("core") || id.contains("orbital")) return "technomancy";
        return "";
    }

    private static void put(Map<String, Double> stats, Object... pairs) {
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            stats.put(String.valueOf(pairs[i]), ((Number) pairs[i + 1]).doubleValue());
        }
    }

    public static StatBlock statBlock(String path, Iterable<String> unlocked) {
        return StatBlock.from(totalStats(path, unlocked));
    }

    private static String cleanPath(String path) {
        if (path == null) return "";
        String clean = path.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z_]", "");
        if (clean.contains("warrior")) return "warrior";
        if (clean.contains("archer")) return "archer";
        if (clean.contains("mage") || clean.contains("wizard") || clean.contains("magician")) return "mage";
        if (clean.contains("rogue")) return "rogue";
        return clean;
    }

    private static void generatePath(Map<String, SkillNode> nodes, Map<String, SkillPassive> passives, String path, List<Theme> themes) {
        String rootId = path + "_root";
        nodes.put(rootId, new SkillNode(rootId, path, cap(path) + " Initiate", "Begin the " + cap(path) + " path.", ROOT_ICONS.get(path), 0, 0, 0, List.of(), stats("max_health", 1.0)));
        int branchCount = themes.size();
        for (int branch = 0; branch < branchCount; branch++) {
            Theme theme = themes.get(branch);
            int x = statLaneX(branch, branchCount);
            String parent = rootId;
            for (int step = 1; step <= 25; step++) {
                int y = statLaneY(step);
                String id = path + "_" + safe(theme.name()) + "_" + step;
                int cost = step % 5 == 0 ? 2 : 1;
                Map<String, Double> stat = scaled(theme.stats(), step % 5 == 0 ? 1.45D : 1.0D);
                nodes.put(id, new SkillNode(id, path, theme.name() + " " + roman((step - 1) % 5 + 1), "A " + theme.name().toLowerCase() + " upgrade for the " + cap(path) + " tree.", theme.icon(), cost, x, y, List.of(parent), stat));
                parent = id;
                if (step % 5 == 0) {
                    parent = cluster(nodes, path, theme, id, x, y);
                }
            }
        }
        addPassives(nodes, passives, path, rootId);
    }

    static int statLaneX(int branch, int branches) {
        return (2 * branch - branches + 1) * 141;
    }

    static int statLaneY(int step) {
        return -164 - (step - 1) * 72 - (step - 1) / 5 * 169;
    }

    private static String cluster(Map<String, SkillNode> nodes, String path, Theme theme, String baseId, int x, int y) {
        String hubId = baseId + "_keystone";
        ArrayList<String> prereqs = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String id = baseId + "_cluster_" + i;
            int sx = x + (2 * i - 3) * 34;
            nodes.put(id, new SkillNode(id, path, theme.name() + " Anchor " + (i + 1),
                    "A nearby unlock that powers the larger node.", theme.icon(), 1, sx, y - 70,
                    List.of(baseId), scaled(theme.stats(), 0.75D)));
            prereqs.add(id);
        }
        nodes.put(hubId, new SkillNode(hubId, path, theme.name() + " Keystone",
                "A larger breakthrough unlocked by the surrounding anchors.", theme.icon(), 4, x, y - 154,
                prereqs, scaled(theme.stats(), 2.2D)));
        return hubId;
    }

    private static void addPassives(Map<String, SkillNode> nodes, Map<String, SkillPassive> passives, String path, String rootId) {
        List<PassiveSpec> specs = orderedPassivesForLayout(path);
        int abilityCount = switch (path) {
            case "warrior" -> 1;
            case "mage" -> 2;
            default -> 0;
        };
        int abilityRow = (specs.size() - abilityCount + 3) / 4;
        for (int i = 0; i < specs.size(); i++) {
            PassiveSpec spec = specs.get(i);
            int layoutIndex = i < abilityCount ? abilityRow * 4 + i : i - abilityCount;
            String displayIcon = passiveDisplayIcon(path, spec.title(), spec.icon());
            int group = layoutIndex / 4;
            int slot = layoutIndex % 4;
            int cx = (2 * slot - 3) * 268;
            int cy = 255 + group * 310;
            String passiveId = path + "_" + safe(spec.title()) + "_passive";
            ArrayList<String> req = new ArrayList<>();
            for (int j = 0; j < 6; j++) {
                String id = passiveId + "_rune_" + j;
                int sx = cx + (2 * j - 5) * 34;
                int sy = cy - 108;
                String parent = j == 0 ? rootId : passiveId + "_rune_" + (j - 1);
                nodes.put(id, new SkillNode(id, path, spec.title() + " Rune " + (j + 1), "A prerequisite rune for " + spec.title() + ".", displayIcon, 2, sx, sy, List.of(parent), passivePrepStats(path, spec.icon(), j)));
                req.add(id);
            }
            String description = TreeSkillDamage.append(passiveId, spec.description());
            nodes.put(passiveId, new SkillNode(passiveId, path, spec.title(), description, displayIcon, spec.cost(), cx, cy, req, passiveCoreStats(path, spec.icon())));
            passives.put(passiveId, new SkillPassive(passiveId, path, spec.title(), description, displayIcon));
        }
    }

    private static List<PassiveSpec> orderedPassivesForLayout(String path) {
        PassiveSpec[] specs = PASSIVE_SPECS.get(path);
        ArrayList<PassiveSpec> ordered = new ArrayList<>();
        switch (path) {
            case "warrior" -> ordered.add(p("Shield Relay",
                    "Use the Siege Class Skill key while aiming at an ally or Recruit within 14 blocks. Jump beside them, repel nearby light enemies, and grant Resistance II for 5s. Cooldown: 25s.", "shield", 8));
            case "mage" -> {
                ordered.add(p("Rift Convergence",
                        "Use the Siege Class Skill key to pull light enemies for 2s. Allied elemental hits inside the rift can change the final burst. Cooldown: 40s.", "void", 3));
                ordered.add(p("Spell Imbue",
                        "Weapon hits gain damage from your strongest element. Every 3 hits can apply a reaction aura, at most once every 2.5s.", "mana", 3));
            }
            default -> {
            }
        }
        if (specs == null) {
            return ordered;
        }
        for (PassiveSpec spec : specs) {
            if (!isSecretPassiveTitle(path, spec.title())) {
                ordered.add(spec);
            }
        }
        for (PassiveSpec spec : specs) {
            if (isSecretPassiveTitle(path, spec.title())) {
                ordered.add(spec);
            }
        }
        return ordered;
    }

    private static boolean isSecretPassiveTitle(String path, String title) {
        return isSecretPassiveNode(path + "_" + safe(title) + "_passive");
    }

    private static Map<String, Double> passivePrepStats(String path, String icon, int index) {
        return switch (path) {
            case "warrior" -> stats(index % 2 == 0 ? "melee_damage" : "max_health", index % 2 == 0 ? 0.018 : 1.2);
            case "archer" -> stats(index % 2 == 0 ? "projectile_damage" : ("throw".equals(icon) ? "throw_damage" : "pierce_damage"), 0.02);
            case "mage" -> stats(index % 2 == 0 ? "magic_damage" : "mana_efficiency", 0.018);
            default -> stats(index % 2 == 0 ? "crit_damage" : "evasion", index % 2 == 0 ? 0.02 : 0.008);
        };
    }

    private static Map<String, Double> passiveCoreStats(String path, String icon) {
        return switch (path) {
            case "warrior" -> stats("melee_damage", 0.035, "max_health", 2.0);
            case "archer" -> stats("projectile_damage", 0.035, "pierce_damage", 0.025);
            case "mage" -> stats("magic_damage", 0.035, "mana_efficiency", 0.025);
            default -> stats("crit_damage", 0.035, "evasion", 0.015);
        };
    }

    private static Map<String, Double> scaled(Map<String, Double> in, double scale) { Map<String, Double> out = new LinkedHashMap<>(); in.forEach((k, v) -> out.put(k, v * scale)); return out; }
    private static Map<String, Double> stats(Object... data) { Map<String, Double> m = new LinkedHashMap<>(); for (int i = 0; i < data.length; i += 2) m.put((String) data[i], ((Number) data[i + 1]).doubleValue()); return m; }
    private static String safe(String text) { return text.toLowerCase().replace("'", "").replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", ""); }
    private static String passiveDisplayIcon(String path, String title, String fallback) {
        return switch (path + ":" + safe(title)) {
            case "warrior:last_stand" -> "minecraft:totem_of_undying";
            case "warrior:siege_guardian" -> "minecraft:iron_bars";
            case "warrior:blood_oath" -> "minecraft:redstone";
            case "warrior:guardian_wall" -> "minecraft:shield";
            case "warrior:aldous" -> "minecraft:diamond_axe";
            case "warrior:dragonsteel_hide" -> "minecraft:dragon_breath";
            case "warrior:banner_rally" -> "minecraft:blue_banner";
            case "warrior:banner_of_last_war" -> "minecraft:red_banner";
            case "warrior:wardens_revenge" -> "minecraft:warden_spawn_egg";
            case "warrior:shield_counter" -> "minecraft:iron_door";
            case "warrior:colossus_grip" -> "minecraft:diamond_sword";
            case "warrior:crownbreaker" -> "minecraft:golden_helmet";
            case "warrior:oathbound_recovery" -> "minecraft:golden_apple";
            case "warrior:cavalier_rush" -> "minecraft:saddle";
            case "warrior:trollhide_surge" -> "minecraft:mossy_cobblestone";
            case "warrior:paladin_vow" -> "minecraft:glowstone_dust";
            case "warrior:war_cry" -> "minecraft:goat_horn";
            case "warrior:kings_anchor" -> "minecraft:lodestone";
            case "warrior:shield_crush" -> "minecraft:iron_pickaxe";
            case "warrior:golem_heart" -> "minecraft:iron_block";
            case "warrior:golem_slam" -> "minecraft:iron_block";
            case "warrior:blazing_lion" -> "minecraft:blaze_powder";
            case "warrior:fire_giant" -> "minecraft:magma_block";
            case "warrior:golems_vow" -> "minecraft:nether_star";
            case "warrior:mountain_blood" -> "minecraft:pointed_dripstone";
            case "warrior:heaven_splitter" -> "minecraft:diamond_sword";
            case "warrior:castle_rook" -> "minecraft:stone_bricks";
            case "warrior:kingdom_emperor" -> "minecraft:diamond_helmet";
            case "warrior:kingbreaker_duel" -> "minecraft:bell";
            case "warrior:blade_colossus" -> "minecraft:diamond_sword";
            case "warrior:kings_favourite" -> "minecraft:emerald";
            case "warrior:ice_field" -> "minecraft:packed_ice";
            case "warrior:hell" -> "minecraft:magma_block";
            case "warrior:frost_monarch" -> "minecraft:blue_ice";
            case "warrior:general_quake" -> "minecraft:stone_bricks";
            case "warrior:musou_no_hitotachi" -> "minecraft:lightning_rod";
            case "archer:supershot" -> "minecraft:spectral_arrow";
            case "archer:bodkin_pierce" -> "minecraft:crossbow";
            case "archer:hunters_mark" -> "minecraft:target";
            case "archer:volley_rhythm" -> "minecraft:arrow";
            case "archer:windstring" -> "minecraft:feather";
            case "archer:falcon_focus" -> "minecraft:spyglass";
            case "archer:dragonpiercer" -> "minecraft:dragon_head";
            case "archer:trappers_snare" -> "minecraft:cobweb";
            case "archer:skirmisher_step" -> "minecraft:rabbit_foot";
            case "archer:stormbow_charge" -> "minecraft:lightning_rod";
            case "archer:needle_rain" -> "minecraft:pointed_dripstone";
            case "archer:longshot_discipline" -> "minecraft:spyglass";
            case "archer:throwers_flourish" -> "minecraft:trident";
            case "archer:clean_kill" -> "minecraft:iron_axe";
            case "archer:arrow_economy" -> "minecraft:arrow";
            case "archer:predator_calm" -> "minecraft:phantom_membrane";
            case "archer:magic_archer" -> "minecraft:amethyst_shard";
            case "archer:ricochet_shot" -> "minecraft:slime_ball";
            case "archer:scatter_finish" -> "minecraft:firework_star";
            case "archer:sniper" -> "minecraft:spyglass";
            case "archer:fire_work_show" -> "minecraft:firework_rocket";
            case "archer:constellation_hunt" -> "minecraft:nether_star";
            case "archer:arrow_domain" -> "minecraft:end_portal_frame";
            case "archer:heavenly_pin" -> "minecraft:glowstone";
            case "archer:royal_formation" -> "minecraft:blue_banner";
            case "archer:arrow_cloud" -> "minecraft:white_wool";
            case "mage:pyroclast_overload" -> "minecraft:blaze_rod";
            case "mage:cryo_lock" -> "minecraft:blue_ice";
            case "mage:storm_conduit" -> "minecraft:lightning_rod";
            case "mage:blood_pact" -> "minecraft:red_dye";
            case "mage:holy_pulse" -> "minecraft:glowstone_dust";
            case "mage:void_echo" -> "minecraft:ender_pearl";
            case "mage:rooted_mana" -> "minecraft:azalea";
            case "mage:evokers_return" -> "minecraft:evoker_spawn_egg";
            case "mage:arcane_surge" -> "minecraft:amethyst_cluster";
            case "mage:mana_well" -> "minecraft:lapis_block";
            case "mage:spellguard" -> "minecraft:totem_of_undying";
            case "mage:quick_chant" -> "minecraft:writable_book";
            case "mage:elemental_roulette" -> "minecraft:clock";
            case "mage:meteor_memory" -> "minecraft:fire_charge";
            case "mage:abyssal_bargain" -> "minecraft:purple_dye";
            case "mage:radiant_ward" -> "minecraft:sea_lantern";
            case "mage:chrono_reversal" -> "minecraft:recovery_compass";
            case "mage:night_witch" -> "minecraft:amethyst_shard";
            case "mage:solar_eclipse" -> "minecraft:daylight_detector";
            case "mage:mana_implosion" -> "minecraft:ender_eye";
            case "mage:unlawful_art" -> "minecraft:enchanted_book";
            case "mage:phoenix_master" -> "minecraft:fire_charge";
            case "mage:dire_wolf" -> "minecraft:lightning_rod";
            case "mage:grimoire_aegis" -> "minecraft:chiseled_bookshelf";
            case "mage:grand_archivum" -> "minecraft:bookshelf";
            case "rogue:venom_edge" -> "minecraft:spider_eye";
            case "rogue:shadow_step" -> "minecraft:ender_pearl";
            case "rogue:tiger_claw" -> "minecraft:shears";
            case "rogue:backstab_ambush" -> "minecraft:iron_sword";
            case "rogue:smoke_veil" -> "minecraft:gunpowder";
            case "rogue:cutpurse_luck" -> "minecraft:emerald";
            case "rogue:nightblade_rhythm" -> "minecraft:amethyst_shard";
            case "rogue:silent_needle" -> "minecraft:snowball";
            case "rogue:glass_cannon" -> "minecraft:glass";
            case "rogue:lotus_recovery" -> "minecraft:lily_pad";
            case "rogue:saboteurs_mark" -> "minecraft:tnt";
            case "rogue:specter_recall" -> "minecraft:ender_eye";
            case "rogue:moonlit_crit" -> "minecraft:clock";
            case "rogue:poison_bloom" -> "minecraft:poisonous_potato";
            case "rogue:final_whisper" -> "minecraft:iron_sword";
            case "rogue:evasive_dodge" -> "minecraft:rabbit_foot";
            case "rogue:kill_all_at_once" -> "minecraft:diamond_sword";
            case "rogue:executor" -> "minecraft:diamond_axe";
            case "rogue:true_assassin" -> "minecraft:player_head";
            case "rogue:pirate_armada" -> "minecraft:tnt";
            case "rogue:pirates_graveyard" -> "minecraft:soul_lantern";
            case "rogue:afterimage_massacre" -> "minecraft:amethyst_shard";
            case "rogue:kill_contract" -> "minecraft:map";
            case "rogue:dazzling_cut" -> "minecraft:diamond_sword";
            case "rogue:thorned_rose" -> "minecraft:rose_bush";
            case "rogue:shadow_theatre" -> "minecraft:phantom_membrane";
            case "rogue:time_freeze" -> "minecraft:clock";
            case "rogue:ninjutsu" -> "minecraft:gunpowder";
            case "rogue:mirror_self" -> "minecraft:player_head";
            case "rogue:thunder_bite" -> "minecraft:lightning_rod";
            default -> fallback;
        };
    }
    private static String cap(String text) { return text.substring(0, 1).toUpperCase() + text.substring(1); }
    private static String roman(int i) { return switch (i) { case 1 -> "I"; case 2 -> "II"; case 3 -> "III"; case 4 -> "IV"; default -> "V"; }; }
    private record Theme(String name, String icon, Map<String, Double> stats) {}
    private static double stat(Map<String, Double> stats, String key) { return stats.getOrDefault(key, 0.0D); }
    private static double statAny(Map<String, Double> stats, String... keys) {
        double total = 0.0D;
        for (String key : keys) total += stat(stats, key);
        return total;
    }
    public record StatBlock(
            double maxHealth,
            double meleeDamage,
            double movementSpeed,
            double armor,
            double armorToughness,
            double attackSpeed,
            double knockbackResist,
            double luck,
            double fireDamage,
            double iceDamage,
            double lightningDamage,
            double poisonDamage,
            double bloodDamage,
            double holyDamage,
            double enderDamage,
            double evocationDamage,
            double aquaDamage,
            double eldritchDamage,
            double abyssalDamage,
            double technomancyDamage,
            double magicDamage,
            double healingBonus,
            double mana,
            double cooldownReduction,
            double castSpeed,
            double spellResist,
            double manaEfficiency,
            double projectileDamage,
            double throwDamage,
            double evasion,
            double lifeSteal
    ) {
        public static StatBlock empty() {
            return from(Map.of());
        }

        public static StatBlock from(Map<String, Double> stats) {
            double all = stat(stats, "all_damage");
            return new StatBlock(
                    stat(stats, "max_health") + stat(stats, "max_health_percent") * 20.0D,
                    statAny(stats, "melee_damage", "attack_damage") + all,
                    stat(stats, "movement_speed"),
                    stat(stats, "armor"),
                    stat(stats, "armor_toughness"),
                    stat(stats, "attack_speed"),
                    stat(stats, "knockback_resist"),
                    stat(stats, "luck"),
                    statAny(stats, "fire_damage", "fire_spell_power"),
                    statAny(stats, "ice_damage", "ice_spell_power"),
                    statAny(stats, "lightning_damage", "lightning_spell_power"),
                    statAny(stats, "poison_damage", "nature_spell_power"),
                    statAny(stats, "blood_damage", "blood_spell_power"),
                    statAny(stats, "holy_damage", "holy_spell_power"),
                    statAny(stats, "ender_damage", "ender_spell_power"),
                    statAny(stats, "evocation_damage", "evocation_spell_power"),
                    statAny(stats, "aqua_damage", "aqua_spell_power"),
                    statAny(stats, "eldritch_damage", "eldritch_spell_power"),
                    statAny(stats, "abyssal_damage", "abyssal_spell_power"),
                    statAny(stats, "technomancy_damage", "technomancy_spell_power"),
                    statAny(stats, "magic_damage", "spell_power") + all,
                    statAny(stats, "healing_bonus", "healing_power", "heal_bonus"),
                    stat(stats, "max_mana"),
                    stat(stats, "cooldown_reduction"),
                    statAny(stats, "cast_speed", "cast_time_reduction"),
                    stat(stats, "spell_resist"),
                    statAny(stats, "mana_efficiency", "mana_regen_speed"),
                    stat(stats, "projectile_damage") + all,
                    stat(stats, "throw_damage") + all,
                    stat(stats, "evasion"),
                    statAny(stats, "life_steal", "lifesteal")
            );
        }
    }
    private record PassiveSpec(String title, String description, String icon, int cost) {}
    private static PassiveSpec p(String title, String description, String icon) { return new PassiveSpec(title, description, icon, 12); }
    private static PassiveSpec p(String title, String description, String icon, int cost) { return new PassiveSpec(title, description, icon, cost); }
}

