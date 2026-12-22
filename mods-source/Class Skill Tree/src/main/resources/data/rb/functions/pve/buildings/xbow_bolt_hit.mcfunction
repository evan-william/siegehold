execute at @e[tag=PVEEnemy,distance=..4.2,limit=1,sort=nearest] run tp @s ~ ~1 ~
execute at @s as @e[type=phantom,tag=!PVEDefender,distance=..4.2,limit=1,sort=nearest] run damage @s 24 minecraft:arrow
execute at @s as @e[type=iceandfire:fire_dragon,tag=!PVEDefender,distance=..4.8,limit=1,sort=nearest] run damage @s 34 minecraft:arrow
execute at @s as @e[type=iceandfire:ice_dragon,tag=!PVEDefender,distance=..4.8,limit=1,sort=nearest] run damage @s 34 minecraft:arrow
execute at @s as @e[type=iceandfire:lightning_dragon,tag=!PVEDefender,distance=..4.8,limit=1,sort=nearest] run damage @s 34 minecraft:arrow
execute at @s as @e[tag=PVEEnemy,tag=PVEFlying,type=!phantom,type=!iceandfire:fire_dragon,type=!iceandfire:ice_dragon,type=!iceandfire:lightning_dragon,distance=..4.2,limit=1,sort=nearest] run damage @s 22 minecraft:arrow
execute at @s as @e[tag=PVEEnemy,tag=!PVEFlying,type=!phantom,type=!iceandfire:fire_dragon,type=!iceandfire:ice_dragon,type=!iceandfire:lightning_dragon,distance=..4.2,limit=1,sort=nearest] run damage @s 12 minecraft:arrow
execute if entity @s[tag=PVEXbowFireBolt] at @s as @e[tag=PVEEnemy,distance=..4.2,limit=1,sort=nearest] run effect give @s minecraft:glowing 3 0 true
execute if entity @s[tag=PVEXbowFireBolt] at @s run particle minecraft:flame ~ ~ ~ 0.55 0.55 0.55 0.05 22 normal
execute if entity @s[tag=PVEXbowIceBolt] at @s as @e[tag=PVEEnemy,distance=..4.2,limit=1,sort=nearest] run effect give @s minecraft:slowness 5 2 true
execute if entity @s[tag=PVEXbowIceBolt] at @s run particle minecraft:snowflake ~ ~ ~ 0.55 0.55 0.55 0.05 28 normal
particle minecraft:crit ~ ~ ~ 0.35 0.35 0.35 0.08 18 normal
particle minecraft:electric_spark ~ ~ ~ 0.25 0.25 0.25 0.03 8 normal
playsound minecraft:entity.arrow.hit_player master @a[distance=..60] ~ ~ ~ 1.2 1.3
kill @s
