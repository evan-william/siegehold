package com.rabpitz.classskilltree.data;

import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

public final class CreatureSkills {
    private record Skill(String name,String text,String level2,String level3,String level4) {}
    private static final List<Skill> ANGEL = List.of(
            new Skill("Empower","For 20s, landed melee swings send an 8-block slash for 50/70/90/120% WAD. Undead have a 10/12/15/20% chance to take a second strike or be banished below half health. 20s cooldown.","Serrated edge","Twin wake","Radiant cross-cut"),
            new Skill("Heavenly Host","Summon 3/4/6/8 winged allies at skill levels 1/2/3/4 for 25s. At level 4, the host includes two heavily equipped Angel Mages. 40s cooldown.","Four allies and a winged sigil","Six allies and coronation rings","Eight allies and a celestial descent"),
            new Skill("Sanctuary","Raise a 6/8/10/12-block dome for 10/12/14/16s. Allies regenerate and take 20/25/30/40% less damage. Undead and Demons are burned and slowed. 35s cooldown.","Outer ribs","Orbiting seals","Bloom of light"),
            new Skill("Divine Verdict","Rise and pin enemies in a frontal cone. Swing a celestial greatsword to send a 30-block wave for 500/800/1000/1500% WAD. Add 500 percentage points against undead. Holy Corrosion lasts 5s, or 2.5s on heavy enemies. 70s cooldown, 35s on a miss.","Gold-edged blade","Crown of blades","Split sky"));
    private static final List<Skill> LICH = List.of(
            new Skill("Soulfrost Barrage","Fire 3/4/5/6 soul bursts for 50/85/130/190% MD each. Contact heals you by 1 HP and slows enemies. 8s cooldown.","Bone crest","Split soul flame","Spectral wake"),
            new Skill("Legion of the Damned","Raise 6/10/16/20 undead at skill levels 1/2/3/4 for 30s. Soldiers, archers, and mages spread Dread and gain better gear with each level. 35s cooldown.","Ten undead and a runic grave","Sixteen undead and chains","Twenty undead and phylactery gates"),
            new Skill("Soul Siphon Nova","Chain enemies in a 7/9/11/13-block radius for 110/180/270/400% MD. Heal 4/6/8/10 HP per target, respecting the heal cap. 22s cooldown.","Bone clasps","Soul tethers","Runic heart"),
            new Skill("Cataclysm of the Phylactery","Suspend Lockdown and Holy Stun for 8s. Drop soul pillars every half-second for 50/80/125/190% MD. Heal for 10% of the HP each pillar actually removes, up to 2 HP per pillar. The storm inflicts Wither and Blindness. 70s cooldown.","Crystal orbit","Storm crown","Phylactery fracture"));

    private CreatureSkills() {}

    public static final float DAEMON_FIRE_BONUS = .35F, DEMON_FIRE_BONUS = .20F;
    public static final float DAEMON_COMBUST = .20F, DEMON_COMBUST = .10F, SOULBRAND_COMBUST = .40F;
    public static final float NON_AXE_MULTIPLIER = .01F, SOUL_REAP_CHANCE = .20F, SOUL_REAP_DAMAGE = .70F;

    public static float daemonDamageTaken(float health,float maxHealth){
        return Math.max(.01F,Math.min(1,health/Math.max(1,maxHealth)));
    }

    private static final List<Skill> DAEMON = List.of(
            new Skill("Ember Harvest","For 20s, enemy kills create up to 6/7/8/10 orbiting fireballs. When the effect ends, each fireball hunts a different enemy within 24 blocks and explodes in a 3x3 area for 200/300/350/400 damage and Wither. 30s cooldown.","Seven fireballs","Eight brighter fireballs","Ten fireballs and the largest impact crest"),
            new Skill("Soulbrand","Ignite your weapon arm for 25s. Axe hits raise Combustion to 40% and have a separate 20% chance to rip out the target's soul, stunning it for 2s and dealing 70% of its maximum HP as damage that bypasses defense. 50s cooldown.","Crimson soul flare","Triple flame wake","Full infernal soul crest"),
            new Skill("Possession Gaze","Each visible enemy mob in a 30-block frontal cone has a 10% chance to turn against nearby enemies for 15/18/25/30s. Enemy Recruits can be possessed. 50s cooldown.","Longer possession and a wider cast flare","Longer possession and a layered cast flare","Full-length possession and the infernal seal"),
            new Skill("Hellgate","Open Hellgate for 25s after a brief ritual. Every 3s it sends demons through the portal. Enemies in an 18/20/24/30-block square burn for 100/120/150/200 damage per second. Meteor impacts deal 30/45/60/75 damage. Allies gain Regeneration and Strength. 90s cooldown.","Stronger demons and a spinning rune frame","Additional meteors and counter-rotating seals","Elite demon waves and the full infernal crown"));

    public static boolean has(String id) { return id.equals("creature_archangel") || id.equals("creature_lich") || id.equals("creature_demon_lord"); }

    public record Innate(String title,String ability,String description) {}

    public static Innate basePassive(String form) {
        return switch(form){
            case "creature_angel" -> new Innate("Angel","Holy Fear","Deal 10% more physical and magic damage and an additional 20% against undead. Attacks have a 10% chance to frighten undead for 8s. Take 15% more damage from undead and 10% more from projectiles.");
            case "creature_undead" -> new Innate("Undead","Dread Aura","Every 4s, nearby enemy Recruits can be frightened for 4s. Undead leave you alone unless provoked. You survive ordinary damage at 1 HP, but Lockdown suppresses attacks. Rotten Flesh restores 1 HP per piece. External healing and regeneration are blocked.");
            case "creature_archangel" -> new Innate("Archangel","Seraphic Awakening","Gain 25% weapon damage and deal 35% more damage to undead. Take 15% less from undead. Holy Fear has a 40% chance. The seventh melee hit releases Holy Slash. Double-tap Jump for 10s of free flight, followed by a 30s cooldown.");
            case "creature_lich" -> new Innate("Lich","Phylactery","Keep Dread Aura and the 1 HP Lockdown. Soul Orbs restore health and mana. Rotten Flesh restores 1 HP per piece. Sunlight no longer burns you and Holy Stun lasts half as long. External healing and regeneration are blocked.");
            case "creature_demon" -> new Innate("Demon","Infernal Blood","Immune to fire, Fire spells and harmful status effects. Fire spells deal 20% more damage. Axe hits and spells have a 10% chance to instantly burn an enemy with lower maximum HP to ash. Non-axe weapon attacks lose 99% damage.");
            case "creature_demon_lord" -> new Innate("Daemon","Infernal Ascension","Immune to fire, Fire spells and harmful status effects. Fire spells deal 35% more damage. Axe hits and spells have a 20% chance to instantly burn an enemy with lower maximum HP to ash. Non-axe weapon attacks lose 99% damage. Damage taken is reduced by your missing health percentage, up to 99%.");
            default -> null;
        };
    }

    public static String skillName(String id,int slot) {
        return signatureSkills(id).get(slot).name;
    }

    private static List<Skill> signatureSkills(String id) {
        return id.equals("creature_demon_lord")?DAEMON:id.equals("creature_archangel")?ANGEL:LICH;
    }

    public static String[][] tooltips(String id,IntFunction<String> keys){
        List<Skill> skills=signatureSkills(id);
        String[][] rows=new String[skills.size()][6];
        for(int index=0;index<skills.size();index++){
            Skill skill=skills.get(index);
            String key=keys.apply(index);
            rows[index]=new String[]{key.isEmpty()?skill.name:key+" / "+skill.name,skill.text,
                    "Lv.1 / Base model.", "Lv.2 / "+skill.level2+".", "Lv.3 / "+skill.level3+".", "Lv.4 / "+skill.level4+"."};
        }
        return rows;
    }

    static void tree(Map<String,SkillNode> nodes,Map<String,SkillPassive> passives){
        node(nodes,"root","Creature","Build your attributes or unlock two equippable skills.",
                "minecraft:soul_lantern",0,0,0,"",Map.of());
        statBranch(nodes, "vitality", "Soul Vessel", "minecraft:golden_apple", 0,
                Map.of("max_health", 1.5), Map.of("max_health", 3.0, "spell_resist", .025),
                Map.of("max_health_percent", .02, "armor", .22));
        statBranch(nodes, "guard", "Unnatural Guard", "minecraft:iron_chestplate", 1,
                Map.of("armor", .6, "knockback_resist", .012), Map.of("armor", 1.2, "armor_toughness", .6),
                Map.of("armor_toughness", .27, "knockback_resist", .014));
        statBranch(nodes, "edge", "Otherworldly Edge", "minecraft:iron_sword", 2,
                Map.of("melee_damage", .023), Map.of("melee_damage", .05, "attack_speed", .04),
                Map.of("melee_damage", .025, "crit_chance", .008));
        statBranch(nodes, "focus", "Spirit Focus", "minecraft:amethyst_shard", 3,
                Map.of("spell_power", .022), Map.of("spell_power", .05, "spell_resist", .02),
                Map.of("spell_power", .026, "cast_speed", .012));
        statBranch(nodes, "mana", "Deep Reserve", "minecraft:lapis_lazuli", 4,
                Map.of("max_mana", 8.0), Map.of("max_mana", 18.0, "mana_regen_speed", .04),
                Map.of("max_mana", 9.0, "mana_regen_speed", .018));
        statBranch(nodes, "stride", "Unbound Stride", "minecraft:feather", 5,
                Map.of("movement_speed", .009), Map.of("movement_speed", .025, "evasion", .025),
                Map.of("movement_speed", .010, "evasion", .014));
        statBranch(nodes, "bulwark", "Spellbreaker", "minecraft:shield", 6,
                Map.of("spell_resist", .017), Map.of("spell_resist", .035, "armor", .55),
                Map.of("spell_resist", .022, "armor_toughness", .22));
        statBranch(nodes, "hunt", "Planar Hunt", "minecraft:spectral_arrow", 7,
                Map.of("projectile_damage", .026), Map.of("projectile_damage", .05, "boss_damage", .035),
                Map.of("projectile_damage", .024, "pierce_damage", .020));
        statBranch(nodes, "ritual", "Quick Ritual", "minecraft:clock", 8,
                Map.of("cast_speed", .016), Map.of("cast_speed", .038, "cooldown_reduction", .018),
                Map.of("cast_speed", .017, "cooldown_reduction", .009));
        statBranch(nodes, "rhythm", "Relentless Form", "minecraft:blaze_rod", 9,
                Map.of("attack_speed", .018), Map.of("attack_speed", .045, "crit_damage", .032),
                Map.of("attack_speed", .017, "crit_damage", .024));

        node(nodes,"light_feet","Light Feet","Movement Speed +2%.","minecraft:leather_boots",1,-352,-90,"root",Map.of("movement_speed",.02));
        node(nodes,"light_feet_2","Light Feet II","Movement Speed +2%.","minecraft:leather_boots",1,-282,-90,"light_feet",Map.of("movement_speed",.02));
        node(nodes,"light_feet_3","Light Feet III","Movement Speed +2%.","minecraft:leather_boots",1,-210,-90,"light_feet_2",Map.of("movement_speed",.02));
        node(nodes,"soft_landing","Soft Landing","Fall Damage -30%.","minecraft:feather",1,-421,-90,"light_feet",Map.of("fall_damage",-.30));
        node(nodes,"momentum","Momentum","A mobility skill primes your next hit within 4 seconds for +10% damage.","minecraft:sugar",3,-495,-90,"soft_landing",Map.of());
        node(nodes,"command_presence","Command Presence","Your Recruits deal 5% more damage within 12 blocks.","minecraft:bell",1,-70,-90,"root",Map.of());
        node(nodes,"steady_ranks","Steady Ranks","Your Recruits take 5% less damage within 12 blocks.","minecraft:shield",1,0,-90,"command_presence",Map.of());
        node(nodes,"steady_pulse","Steady Pulse","Signature skill 1-3 cooldowns are 3% shorter after you evolve.","minecraft:clock",1,212,-90,"root",Map.of());
        node(nodes,"steady_pulse_2","Steady Pulse II","Signature skill 1-3 cooldowns are 6% shorter after you evolve.","minecraft:clock",1,286,-90,"steady_pulse",Map.of());
        node(nodes,"clear_head","Clear Head","Harmful effects expire 10% faster.","minecraft:amethyst_shard",1,360,-90,"steady_pulse",Map.of());
        skill(nodes,passives,"phase_step","Phase Step","Dash 7 blocks and take 40% less damage for 0.4s. 14s cooldown.","minecraft:ender_pearl",0);
        skill(nodes,passives,"haven_leap","Haven Leap","Dash to an ally and ward them or leap to the aimed point. 18s cooldown.","minecraft:rabbit_foot",1);
        skill(nodes,passives,"rally_call","Rally Call","Rally nearby recruits. When alone, rally yourself. 26s cooldown.","minecraft:goat_horn",2);
        skill(nodes,passives,"hold_the_line","Hold the Line","Protect nearby recruits or yourself. 30s cooldown.","minecraft:shield",3);
        skill(nodes,passives,"quicken","Quicken","Recover equipped skills and basic signature skills twice as fast for 6s. 40s cooldown.","minecraft:clock",4);
        skill(nodes,passives,"reprise","Reprise","Recover 40% of your most recent skill's remaining cooldown. Ultimate and Reprise are excluded. 45s cooldown.","minecraft:amethyst_shard",5);
    }

    private static void statBranch(Map<String,SkillNode> nodes,String id,String name,String icon,int branch,
                                   Map<String,Double> regular,Map<String,Double> keystone,Map<String,Double> specialty) {
        int x = SkillTreeDefinitions.statLaneX(branch, 10);
        String parent="root";
        for(int rank=1;rank<=20;rank++){
            int y = -164 - (rank - 1) * 73 - (rank - 1) / 4 * 159;
            String next=id+"_stat_"+rank;
            Map<String,Double> bonus = rank<=4 || rank%2==1 ? regular : specialty;
            node(nodes,next,name+" "+rank,rank<=4 ? "Develop your core attributes."
                    : rank%2==1 ? "Deepen your core training." : "Develop the branch's supporting attributes.",
                    icon,rank<=4?(rank>=3?2:1):rank%4==0?2:1,x,y,parent,bonus);
            parent=next;
            if(rank==4){
                parent=id+"_keystone";
                node(nodes,parent,name+" Keystone","Unlock deeper training in this branch.",icon,4,x,y-145,next,keystone);
            }else if(rank%4==0){
                java.util.ArrayList<String> anchors=new java.util.ArrayList<>(4);
                for(int index=0;index<4;index++){
                    String anchor=id+"_trial_"+rank+"_"+index;
                    node(nodes,anchor,name+" Anchor "+(index+1),"Complete this trial to reach the next breakthrough.",
                            icon,1,x+(2*index-3)*34,y-70,next,index%2==0?regular:specialty);
                    anchors.add("creature_"+anchor);
                }
                parent=id+"_trial_"+rank+"_keystone";
                String key="creature_"+parent;
                nodes.put(key,new SkillNode(key,"creature",name+" Breakthrough "+(rank/4-1),
                        "Complete this circuit to earn its major bonus.",icon,4,x,y-154,anchors,keystone));
            }
        }
    }

    private static void node(Map<String,SkillNode> nodes,String id,String name,String desc,String icon,int cost,
                             int x,int y,String parent,Map<String,Double> stats) {
        String key="creature_"+id;
        nodes.put(key,new SkillNode(key,"creature",name,desc,icon,cost,x,y,parent.isEmpty()?List.of():List.of("creature_"+parent),stats));
    }

    private static void skill(Map<String,SkillNode> nodes,Map<String,SkillPassive> passives,String id,String name,String desc,
                              String icon,int column) {
        int x=(2*column-5)*126;
        String rune=id+"_passive_rune_1";
        String attunement=id+"_passive_rune_2";
        node(nodes,rune,name+" Rune","Begin attuning this skill at Tier D.",icon,1,x,128,"root",Map.of());
        node(nodes,attunement,name+" Attunement","Prepare to unlock "+name+".",icon,1,x,204,rune,Map.of());
        id+="_passive";
        node(nodes,id,name,desc,icon,3,x,280,attunement,Map.of());
        String key="creature_"+id;
        passives.put(key,new SkillPassive(key,"creature",name,desc,icon));
    }
}
