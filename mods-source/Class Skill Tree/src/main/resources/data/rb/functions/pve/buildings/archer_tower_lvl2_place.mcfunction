execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 90
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Archer Tower Lvl 2","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVEArcherTower","PVEArcherTowerLv2","PVEArcherTowerFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEArcherTowerAnchor"]}
summon armor_stand ~ ~7 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Archer Tower Lvl 2","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVEArcherTowerLabel"]}
function rb:pve/buildings/archer_tower_build
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/archer_tower_lvl2_build
defenderstructure legacy_bind
summon recruits:bowman ~ ~6 ~ {CustomName:'{"text":"Tower Archer","color":"aqua","bold":true}',CustomNameVisible:1b,Team:"Defender",Tags:["PVEArcherTowerGuard","PVEDefender"],PersistenceRequired:1b,Invulnerable:1b,ArmorItems:[{id:"magistuarmory:kastenbrust_boots",Count:1b},{},{id:"magistuarmory:kastenbrust_chestplate",Count:1b},{id:"magistuarmory:chapel_de_fer",Count:1b}],HandItems:[{id:"magistuarmory:longbow",Count:1b,tag:{Enchantments:[{id:"minecraft:power",lvl:3s},{id:"minecraft:flame",lvl:1s}]}},{}],Attributes:[{Name:"generic.movement_speed",Base:0.0d},{Name:"generic.follow_range",Base:54.0d}]}
summon recruits:bowman ~1 ~6 ~ {CustomName:'{"text":"Tower Archer","color":"aqua","bold":true}',CustomNameVisible:1b,Team:"Defender",Tags:["PVEArcherTowerGuard","PVEDefender"],PersistenceRequired:1b,Invulnerable:1b,ArmorItems:[{id:"magistuarmory:kastenbrust_boots",Count:1b},{},{id:"magistuarmory:kastenbrust_chestplate",Count:1b},{id:"magistuarmory:chapel_de_fer",Count:1b}],HandItems:[{id:"magistuarmory:longbow",Count:1b,tag:{Enchantments:[{id:"minecraft:power",lvl:3s},{id:"minecraft:flame",lvl:1s}]}},{}],Attributes:[{Name:"generic.movement_speed",Base:0.0d},{Name:"generic.follow_range",Base:54.0d}]}
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Archer Tower Lvl 2 deployed.","color":"aqua"}]
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 1
kill @s
