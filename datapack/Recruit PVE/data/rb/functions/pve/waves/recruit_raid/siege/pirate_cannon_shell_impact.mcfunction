particle minecraft:explosion ~ ~ ~ 0.3 0.3 0.3 0.02 2 force @a
particle minecraft:campfire_cosy_smoke ~ ~ ~ 1.2 0.6 1.2 0.08 55 force @a
playsound minecraft:entity.generic.explode master @a[distance=..90] ~ ~ ~ 3 0.75
execute as @e[type=!player,team=Defender,distance=..3.5,sort=nearest,limit=8] run damage @s 7 minecraft:explosion
execute as @a[team=Defender,distance=..4.5,sort=nearest,limit=8] run damage @s 6 minecraft:explosion
kill @s

