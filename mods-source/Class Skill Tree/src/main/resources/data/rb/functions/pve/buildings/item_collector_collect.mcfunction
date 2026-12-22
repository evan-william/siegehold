playsound minecraft:block.bubble_column.upwards_inside master @a[distance=..60] ~ ~ ~ 0.8 1.4
particle minecraft:end_rod ~ ~2.1 ~ 1.6 0.6 1.6 0.02 16 force
execute as @e[type=item,tag=!PVEAutoSellPayout,distance=..50] at @s facing entity @e[tag=PVEItemCollectorTube,distance=..55,limit=1,sort=nearest] feet run tp @s ^ ^ ^1.25
execute at @e[tag=PVEItemCollectorTube,distance=..8,limit=1,sort=nearest] as @e[type=item,tag=!PVEAutoSellPayout,distance=..2.5] run tp @s ~ ~2.2 ~
