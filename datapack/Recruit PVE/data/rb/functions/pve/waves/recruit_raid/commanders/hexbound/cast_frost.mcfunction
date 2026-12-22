playsound minecraft:block.powder_snow.break master @a[distance=..80] ~ ~ ~ 0.8 0.7
particle minecraft:snowflake ~ ~1.2 ~ 0.7 0.6 0.7 0.05 42 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:snowflake ~ ~1 ~ 1 0.7 1 0.06 60 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 1 minecraft:freeze
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:slowness 4 1 true
