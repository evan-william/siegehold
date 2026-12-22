execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 200
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/emerald_generator_lv3_build
defenderstructure legacy_bind
summon armor_stand ~ ~1 ~ {Marker:1b,Invisible:1b,Invulnerable:1b,NoGravity:1b,Silent:1b,CustomName:'{"text":"Emerald Generator Lvl 3","color":"gold","bold":true}',CustomNameVisible:0b,Tags:["PVEEmeraldGenerator","PVEEmeraldGeneratorLv3","PVEBuilding","PVEDefender"],Team:"Defender"}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEEmeraldGeneratorAnchor"]}
summon armor_stand ~ ~4.4 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Emerald Generator Lvl 3","color":"gold","bold":true}',CustomNameVisible:1b,Tags:["PVEEmeraldGeneratorLabel"]}
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Emerald Generator Lvl 3 deployed. It drops 2 emeralds every 24 seconds.","color":"gold"}]
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 1.0
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.7
playsound minecraft:entity.player.levelup master @a ~ ~ ~ 10000 1.6
particle minecraft:happy_villager ~ ~1.8 ~ 1.6 1.0 1.6 0.04 100 force
kill @s
