execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 90
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/emerald_generator_lv1_build
defenderstructure legacy_bind
summon armor_stand ~ ~1 ~ {Marker:1b,Invisible:1b,Invulnerable:1b,NoGravity:1b,Silent:1b,CustomName:'{"text":"Emerald Generator Lvl 1","color":"green","bold":true}',CustomNameVisible:0b,Tags:["PVEEmeraldGenerator","PVEEmeraldGeneratorLv1","PVEBuilding","PVEDefender"],Team:"Defender"}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEEmeraldGeneratorAnchor"]}
summon armor_stand ~ ~3.6 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Emerald Generator Lvl 1","color":"green","bold":true}',CustomNameVisible:1b,Tags:["PVEEmeraldGeneratorLabel"]}
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Emerald Generator Lvl 1 deployed. It drops 1 emerald every 30 seconds.","color":"green"}]
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 1.4
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.2
particle minecraft:happy_villager ~ ~1.5 ~ 1.2 0.8 1.2 0.04 60 force
kill @s
