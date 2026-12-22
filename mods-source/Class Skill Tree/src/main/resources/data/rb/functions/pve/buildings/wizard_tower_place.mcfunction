execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 91
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Wizard Tower Lvl 1","color":"gold","bold":true}',CustomNameVisible:1b,Tags:["PVEWizardTower","PVEWizardTowerLv1","PVEWizardTowerFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEWizardTowerAnchor"]}
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/wizard_tower_build
defenderstructure legacy_bind
summon recruits:recruit ~0 ~6 ~ {CustomName:'{"text":"Defense Hexfire Wizard","color":"gold","bold":true}',CustomNameVisible:1b,Team:"Defender",Tags:["PVEWizardGuard","PVEDefender","PVEMage"],PersistenceRequired:1b,Invulnerable:1b,NoGravity:1b,ArmorItems:[{id:"cataclysm_spellbooks:ignis_boots",Count:1b},{id:"cataclysm_spellbooks:ignis_leggings",Count:1b},{id:"irons_spellbooks:pyromancer_chestplate",Count:1b},{id:"cataclysm_spellbooks:ignis_helmet",Count:1b}],HandItems:[{id:"irons_spellbooks:netherite_spell_book",Count:1b,tag:{"irons_spellbooks:spell_container":{maxSpells:5,mustEquip:1b,data:[{index:0,id:"irons_spellbooks:firebolt",level:4},{index:1,id:"irons_spellbooks:fireball",level:3},{index:2,id:"cataclysm_spellbooks:incineration",level:2},{index:3,id:"cataclysm_spellbooks:hellish_blade",level:2},{index:4,id:"irons_spellbooks:magic_missile",level:4}],spellWheel:1b}}},{}],Attributes:[{Name:"generic.movement_speed",Base:0.0d},{Name:"generic.follow_range",Base:80d},{Name:"irons_spellbooks:max_mana",Base:1500d},{Name:"irons_spellbooks:spell_power",Base:1.25d},{Name:"irons_spellbooks:fire_spell_power",Base:1.35d}]}
tellraw @a {"text":"[DEFENSE] Wizard Tower Lvl 1 deployed.","color":"gold","bold":true}
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 0.95
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 0.8
kill @s

