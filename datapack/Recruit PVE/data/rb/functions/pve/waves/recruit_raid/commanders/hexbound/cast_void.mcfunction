playsound minecraft:entity.enderman.teleport master @a[distance=..80] ~ ~ ~ 0.7 0.65
particle minecraft:portal ~ ~1.2 ~ 0.7 0.6 0.7 0.10 56 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:dragon_breath ~ ~1 ~ 0.9 0.7 0.9 0.05 60 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 2 minecraft:magic
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:nausea 3 0 true
