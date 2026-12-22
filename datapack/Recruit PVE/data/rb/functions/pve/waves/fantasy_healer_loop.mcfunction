execute as @e[tag=PVEFantasyHealer] at @s run particle minecraft:happy_villager ~ ~1.2 ~ 1.8 0.6 1.8 0.03 16 force @a
execute as @e[tag=PVEFantasyHealer] at @s run effect give @e[tag=PVEEnemy,distance=..9,tag=!PVEFantasyHealer] minecraft:regeneration 3 0 true
execute as @e[tag=PVEFantasyHealer] at @s run effect give @e[tag=PVEEnemy,distance=..9,tag=!PVEFantasyHealer] minecraft:resistance 3 0 true
execute as @e[tag=PVEFantasyHealer] at @s if predicate rb:chance_10 run playsound minecraft:block.beacon.power_select master @a ~ ~ ~ 18 1.35
