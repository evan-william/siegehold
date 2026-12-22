playsound minecraft:block.amethyst_block.chime master @a[distance=..80] ~ ~ ~ 0.7 0.65
particle minecraft:dragon_breath ~ ~1.2 ~ 0.6 0.5 0.6 0.04 36 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:reverse_portal ~ ~1 ~ 0.8 0.6 0.8 0.08 42 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 2 minecraft:magic
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:slowness 3 0 true
