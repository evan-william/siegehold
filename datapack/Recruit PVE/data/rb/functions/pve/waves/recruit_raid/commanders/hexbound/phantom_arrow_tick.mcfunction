scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 85.. run kill @s
execute at @s if entity @e[team=Defender,distance=..72,limit=1] run tp @s ~ ~ ~ facing entity @e[team=Defender,distance=..72,limit=1,sort=nearest] eyes
particle minecraft:ash ~ ~ ~ 0.18 0.18 0.18 0.03 12 force @a
particle minecraft:dust 0.2 0.0 0.45 1.1 ~ ~ ~ 0.06 0.06 0.06 0.01 5 force @a
execute at @s if entity @e[team=Defender,distance=..2.8,limit=1] run function rb:pve/waves/recruit_raid/commanders/hexbound/phantom_hit
tp @s ^ ^ ^2.9
