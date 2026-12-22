particle minecraft:large_smoke ~ ~1 ~ 0.55 0.55 0.55 0.08 45 force @a
playsound minecraft:entity.phantom.hurt master @a ~ ~ ~ 10 0.8 0.7
damage @e[team=Defender,distance=..3.0,limit=1,sort=nearest] 2 minecraft:magic
kill @s
