scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 90.. run kill @s
execute at @s if entity @e[team=Defender,distance=..76,limit=1] run tp @s ~ ~ ~ facing entity @e[team=Defender,distance=..76,limit=1,sort=nearest] eyes
execute at @s run particle minecraft:electric_spark ~ ~ ~ 0.18 0.18 0.18 0.12 20 force @a
execute at @s run particle minecraft:sonic_boom ~ ~ ~ 0.03 0.03 0.03 0.01 1 force @a
execute at @s if entity @e[team=Defender,distance=..3.5,limit=1] run function rb:pve/waves/recruit_raid/commanders/hexbound/spear_hit
tp @s ^ ^ ^3.0
