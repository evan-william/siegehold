team join Defender @s
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
attribute @s generic.max_health base set 120
execute if entity @s[tag=PVEBattleStandardFresh] run data merge entity @s {Health:120f}
tag @s remove PVEBattleStandardFresh
execute if entity @s[tag=PVEBattleStandardResistance] run effect give @e[team=Defender,distance=..96,type=!armor_stand] minecraft:resistance 8 0 false
execute if entity @s[tag=PVEBattleStandardResistance] run effect give @e[tag=PVEDefender,distance=..96,type=!armor_stand] minecraft:resistance 8 0 false
execute if entity @s[tag=PVEBattleStandardSpeed] run effect give @e[team=Defender,distance=..96,type=!armor_stand] minecraft:speed 8 0 false
execute if entity @s[tag=PVEBattleStandardSpeed] run effect give @e[tag=PVEDefender,distance=..96,type=!armor_stand] minecraft:speed 8 0 false
execute if entity @s[tag=PVEBattleStandardRegen] run effect give @e[team=Defender,distance=..96,type=!armor_stand] minecraft:regeneration 8 0 false
execute if entity @s[tag=PVEBattleStandardRegen] run effect give @e[tag=PVEDefender,distance=..96,type=!armor_stand] minecraft:regeneration 8 0 false
particle minecraft:totem_of_undying ~ ~1.2 ~ 2.5 0.4 2.5 0.01 6 normal
execute unless entity @e[tag=PVEBattleStandardAnchor,distance=..7] run kill @s
