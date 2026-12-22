playsound minecraft:entity.lightning_bolt.thunder master @a[distance=..100] ~ ~ ~ 0.35 0.95
particle minecraft:electric_spark ~ ~1.2 ~ 0.7 0.6 0.7 0.10 44 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run particle minecraft:electric_spark ~ ~1 ~ 1.1 0.8 1.1 0.12 70 force @a
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] as @e[team=Defender,distance=..3,sort=nearest,limit=5] run damage @s 2 minecraft:lightning_bolt
execute at @e[team=Defender,sort=nearest,limit=1,distance=..28] run effect give @e[team=Defender,distance=..3] minecraft:mining_fatigue 3 0 true
