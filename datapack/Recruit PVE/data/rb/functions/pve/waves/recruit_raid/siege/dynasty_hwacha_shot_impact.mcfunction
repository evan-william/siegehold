execute as @e[type=!player,team=Defender,distance=..1.35,sort=nearest,limit=5] run damage @s 5 minecraft:arrow
execute as @a[team=Defender,distance=..1.35,sort=nearest,limit=5] run damage @s 4 minecraft:arrow
kill @s
