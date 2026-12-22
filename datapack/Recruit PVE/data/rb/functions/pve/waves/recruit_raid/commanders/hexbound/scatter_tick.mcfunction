scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 90.. run kill @s
execute at @s if entity @e[team=Defender,distance=..72,limit=1] run tp @s ~ ~ ~ facing entity @e[team=Defender,distance=..72,limit=1,sort=nearest] eyes
execute at @s run particle minecraft:reverse_portal ~ ~ ~ 0.12 0.12 0.12 0.08 18 force @a
execute at @s run particle minecraft:dust 0.65 0.0 1.0 1.2 ~ ~ ~ 0.06 0.06 0.06 0.01 5 force @a
execute at @s if entity @e[team=Defender,distance=..3.2,limit=1] run function rb:pve/waves/recruit_raid/commanders/hexbound/scatter_hit
tp @s ^ ^ ^2.7
