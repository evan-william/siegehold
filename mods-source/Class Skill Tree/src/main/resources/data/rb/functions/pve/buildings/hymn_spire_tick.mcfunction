team join Defender @s
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
execute if entity @s[tag=PVEHymnSpireLv1] run attribute @s generic.max_health base set 130
execute if entity @s[tag=PVEHymnSpireLv2] run attribute @s generic.max_health base set 180
execute if entity @s[tag=PVEHymnSpireLv3] run attribute @s generic.max_health base set 240
execute if entity @s[tag=PVEHymnSpireFresh,tag=PVEHymnSpireLv1] run data merge entity @s {Health:130f}
execute if entity @s[tag=PVEHymnSpireFresh,tag=PVEHymnSpireLv2] run data merge entity @s {Health:180f}
execute if entity @s[tag=PVEHymnSpireFresh,tag=PVEHymnSpireLv3] run data merge entity @s {Health:240f}
tag @s remove PVEHymnSpireFresh
execute if entity @s[tag=PVEHymnSpireLv1] run effect give @e[team=Defender,distance=..7,type=!armor_stand] minecraft:resistance 7 0 false
execute if entity @s[tag=PVEHymnSpireLv1] run effect give @e[team=Defender,distance=..7,type=!armor_stand] minecraft:haste 7 0 false
execute if entity @s[tag=PVEHymnSpireLv1] run effect give @e[team=Defender,distance=..7,type=!armor_stand] minecraft:regeneration 4 0 false
execute if entity @s[tag=PVEHymnSpireLv2] run effect give @e[team=Defender,distance=..9,type=!armor_stand] minecraft:resistance 7 0 false
execute if entity @s[tag=PVEHymnSpireLv2] run effect give @e[team=Defender,distance=..9,type=!armor_stand] minecraft:haste 7 0 false
execute if entity @s[tag=PVEHymnSpireLv2] run effect give @e[team=Defender,distance=..9,type=!armor_stand] minecraft:regeneration 5 0 false
execute if entity @s[tag=PVEHymnSpireLv2] run effect give @e[team=Defender,distance=..9,type=!armor_stand] minecraft:speed 7 0 false
execute if entity @s[tag=PVEHymnSpireLv3] run effect give @e[team=Defender,distance=..12,type=!armor_stand] minecraft:resistance 7 1 false
execute if entity @s[tag=PVEHymnSpireLv3] run effect give @e[team=Defender,distance=..12,type=!armor_stand] minecraft:haste 7 1 false
execute if entity @s[tag=PVEHymnSpireLv3] run effect give @e[team=Defender,distance=..12,type=!armor_stand] minecraft:regeneration 5 1 false
execute if entity @s[tag=PVEHymnSpireLv3] run effect give @e[team=Defender,distance=..12,type=!armor_stand] minecraft:speed 7 1 false
particle minecraft:note ~3 ~1.2 ~ 0 0 0 0 1 normal
particle minecraft:note ~-3 ~1.2 ~ 0 0 0 0 1 normal
particle minecraft:happy_villager ~ ~1.1 ~ 5 0.2 5 0.02 10 normal
execute unless entity @e[tag=PVEHymnSpireAnchor,distance=..8] run kill @s
