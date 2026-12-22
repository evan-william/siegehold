scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 100.. run kill @s
particle minecraft:nautilus ~ ~ ~ 0.08 0.08 0.08 0.02 8 force @a
particle minecraft:splash ~ ~ ~ 0.08 0.08 0.08 0.02 4 force @a
execute at @s unless block ~ ~-0.4 ~ minecraft:air unless block ~ ~-0.4 ~ minecraft:cave_air unless block ~ ~-0.4 ~ minecraft:void_air run tag @s add PVEHexboundCoralLanded
execute at @s if entity @s[tag=PVEHexboundCoralLanded] run particle minecraft:soul_fire_flame ~ ~0.25 ~ 0.12 0.08 0.12 0.02 10 force @a
execute at @s unless entity @s[tag=PVEHexboundCoralSpent] if entity @e[team=Defender,distance=..2.2,limit=1] run function rb:pve/waves/recruit_raid/commanders/hexbound/coral_hit
execute unless entity @s[tag=PVEHexboundCoralLanded] run tp @s ~ ~-0.45 ~
