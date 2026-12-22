team join Defender @s
scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 65.. if entity @e[tag=PVEEnemy,distance=0.1..24] run playsound minecraft:item.firecharge.use master @a[distance=..60] ~ ~ ~ 1.4 0.85
execute if score @s Cooldown matches 65.. if entity @e[tag=PVEEnemy,distance=0.1..24] run particle minecraft:flame ~ ~1.4 ~ 0.45 0.45 0.45 0.04 18 normal
execute if score @s Cooldown matches 65.. as @e[tag=PVEEnemy,distance=0.1..24,limit=1,sort=nearest] at @s run function rb:pve/buildings/wizard_fire_explode
execute if score @s Cooldown matches 65.. if entity @e[tag=PVEEnemy,distance=0.1..24] run scoreboard players set @s Cooldown 0
