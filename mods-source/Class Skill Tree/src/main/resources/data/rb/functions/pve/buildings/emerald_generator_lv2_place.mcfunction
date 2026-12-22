execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 150
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/emerald_generator_lv2_build
defenderstructure legacy_bind
summon armor_stand ~ ~1 ~ {Marker:1b,Invisible:1b,Invulnerable:1b,NoGravity:1b,Silent:1b,CustomName:'{"text":"Emerald Generator Lvl 2","color":"aqua","bold":true}',CustomNameVisible:0b,Tags:["PVEEmeraldGenerator","PVEEmeraldGeneratorLv2","PVEBuilding","PVEDefender"],Team:"Defender"}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEEmeraldGeneratorAnchor"]}
summon armor_stand ~ ~4.0 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Emerald Generator Lvl 2","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVEEmeraldGeneratorLabel"]}
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Emerald Generator Lvl 2 deployed. It drops 1 emerald every 25 seconds.","color":"aqua"}]
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 1.25
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.45
particle minecraft:happy_villager ~ ~1.6 ~ 1.4 0.9 1.4 0.04 80 force
kill @s
