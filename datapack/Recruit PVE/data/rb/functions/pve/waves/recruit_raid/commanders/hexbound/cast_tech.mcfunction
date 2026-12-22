playsound minecraft:block.beacon.power_select master @a[distance=..80] ~ ~ ~ 0.65 0.95
particle minecraft:end_rod ~ ~1.2 ~ 0.7 0.5 0.7 0.08 44 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:flash ~ ~1 ~ 0 0 0 0 1 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 2 minecraft:magic
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:glowing 5 0 true
