particle minecraft:explosion_emitter ~ ~0.35 ~ 0 0 0 0 2 force
particle minecraft:cloud ~ ~0.6 ~ 2.2 0.7 2.2 0.18 220 force
particle minecraft:poof ~ ~0.8 ~ 2.2 0.9 2.2 0.16 180 force
particle minecraft:crit ~ ~1.0 ~ 2.1 0.8 2.1 0.25 120 force
particle minecraft:flame ~ ~0.45 ~ 2 0.5 2 0.09 100 force
particle minecraft:large_smoke ~ ~0.9 ~ 2.4 1.0 2.4 0.12 150 force
particle block stone ~ ~0.25 ~ 2.0 0.5 2.0 0.18 110 force
playsound minecraft:entity.generic.explode master @a[distance=..100] ~ ~ ~ 3.6 0.55
playsound minecraft:entity.dragon_fireball.explode master @a[distance=..100] ~ ~ ~ 2.5 0.65
playsound minecraft:entity.warden.sonic_boom master @a[distance=..100] ~ ~ ~ 1.6 0.65
execute as @e[tag=PVEEnemy,distance=..6,type=!item,type=!armor_stand] run damage @s 46 minecraft:explosion
execute as @e[tag=PVEEnemy,distance=6..9,type=!item,type=!armor_stand] run damage @s 23 minecraft:explosion
execute as @e[tag=PVEEnemy,distance=..7,type=!item,type=!armor_stand] run data modify entity @s Fire set value 120s
effect give @e[tag=PVEEnemy,distance=..7,type=!item,type=!armor_stand] minecraft:slowness 6 2 false
effect give @e[tag=PVEEnemy,distance=..7,type=!item,type=!armor_stand] minecraft:weakness 6 1 false
setblock ~ ~ ~ minecraft:air destroy
kill @e[tag=PVEBombTrapLabel,distance=..2]
kill @s
