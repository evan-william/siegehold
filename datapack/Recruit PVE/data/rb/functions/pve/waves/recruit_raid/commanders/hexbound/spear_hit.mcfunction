particle minecraft:electric_spark ~ ~1 ~ 0.9 0.9 0.9 0.18 110 force @a
playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 18 0.7 0.95
damage @e[team=Defender,distance=..3.8,limit=1,sort=nearest] 4 minecraft:lightning_bolt
kill @s
