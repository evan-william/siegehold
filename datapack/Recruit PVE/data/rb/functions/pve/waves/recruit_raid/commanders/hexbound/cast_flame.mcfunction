playsound minecraft:item.firecharge.use master @a[distance=..80] ~ ~ ~ 0.7 0.9
particle minecraft:flame ~ ~1.2 ~ 0.6 0.5 0.6 0.04 36 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:lava ~ ~1 ~ 0.8 0.4 0.8 0.04 20 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 2 minecraft:on_fire
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:weakness 3 0 true
