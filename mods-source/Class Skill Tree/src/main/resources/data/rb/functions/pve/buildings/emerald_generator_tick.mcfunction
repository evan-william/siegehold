team join Defender @s
scoreboard players add @s Cooldown 1
particle minecraft:composter ~ ~1.3 ~ 0.5 0.6 0.5 0.01 2 force
execute if entity @s[tag=PVEEmeraldGeneratorLv1] if score @s Cooldown matches 600.. run function rb:pve/buildings/emerald_generator_payout
execute if entity @s[tag=PVEEmeraldGeneratorLv2] if score @s Cooldown matches 500.. run function rb:pve/buildings/emerald_generator_payout
execute if entity @s[tag=PVEEmeraldGeneratorLv3] if score @s Cooldown matches 480.. run function rb:pve/buildings/emerald_generator_payout
execute unless entity @e[tag=PVEEmeraldGeneratorAnchor,distance=..8] run kill @s
