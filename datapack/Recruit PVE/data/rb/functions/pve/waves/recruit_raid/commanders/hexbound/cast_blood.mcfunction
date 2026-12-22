playsound minecraft:entity.player.attack.sweep master @a[distance=..80] ~ ~ ~ 0.7 0.5
particle minecraft:dust 0.75 0.0 0.05 1.2 ~ ~1.2 ~ 0.7 0.5 0.7 0.04 42 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:dust 0.75 0.0 0.05 1.2 ~ ~1 ~ 0.9 0.7 0.9 0.05 60 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 2 minecraft:magic
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:wither 3 0 true
