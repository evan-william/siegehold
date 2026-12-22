particle minecraft:explosion ~ ~1 ~ 0.3 0.3 0.3 0.03 4 force
particle minecraft:flame ~ ~1 ~ 0.9 0.7 0.9 0.12 80 force
particle minecraft:lava ~ ~1 ~ 0.6 0.5 0.6 0.08 20 force
particle minecraft:large_smoke ~ ~1 ~ 0.8 0.7 0.8 0.08 45 force
playsound minecraft:entity.dragon_fireball.explode master @a[distance=..70] ~ ~ ~ 1.8 0.8
playsound minecraft:item.firecharge.use master @a[distance=..70] ~ ~ ~ 1.4 0.65
execute as @e[tag=PVEEnemy,distance=..3,type=!item,type=!armor_stand] run damage @s 14 minecraft:on_fire
data modify entity @s Fire set value 120s
effect give @e[tag=PVEEnemy,distance=..3,type=!item,type=!armor_stand] minecraft:weakness 3 0 false
