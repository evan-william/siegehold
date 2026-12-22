scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 80.. run kill @s
execute at @s if entity @e[tag=PVEEnemy,distance=..60,limit=1] run tp @s ~ ~ ~ facing entity @e[tag=PVEEnemy,distance=..60,limit=1,sort=nearest] eyes
execute as @s at @s run tp @s ^ ^ ^3.2
particle minecraft:crit ~ ~ ~ 0.05 0.05 0.05 0.03 4 normal
particle minecraft:electric_spark ~ ~ ~ 0.03 0.03 0.03 0.01 2 normal
execute at @s if entity @e[tag=PVEEnemy,distance=..4.2,limit=1] run function rb:pve/buildings/xbow_bolt_hit
