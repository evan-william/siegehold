particle minecraft:dragon_breath ~ ~1 ~ 0.65 0.65 0.65 0.08 80 force @a
playsound minecraft:entity.enderman.teleport master @a ~ ~ ~ 12 0.8 0.65
damage @e[team=Defender,distance=..3.4,limit=1,sort=nearest] 3 minecraft:magic
kill @s
