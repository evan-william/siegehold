execute at @e[tag=PVEAirRepellerCore,distance=..8,limit=1,sort=nearest] run playsound minecraft:block.bubble_column.whirlpool_inside master @a[distance=..70] ~ ~ ~ 0.65 0.5
execute at @e[tag=PVEAirRepellerCore,distance=..8,limit=1,sort=nearest] run playsound minecraft:block.beacon.ambient master @a[distance=..70] ~ ~ ~ 0.35 1.8
execute at @e[tag=PVEAirRepellerCore,distance=..8,limit=1,sort=nearest] run particle minecraft:sweep_attack ~ ~0.2 ~ 2.0 0.7 2.0 0.01 6 force
execute as @e[type=#rb:air_repeller_dragon,tag=!PVEDefender,tag=!SECAllianceAid,distance=..72] at @s facing entity @e[tag=PVEAirRepellerCore,distance=..88,limit=1,sort=nearest] feet run tp @s ^ ^ ^2.23
execute as @e[type=#rb:air_repeller_boss_ghast,tag=!PVEDefender,tag=!SECAllianceAid,distance=..64] at @s facing entity @e[tag=PVEAirRepellerCore,distance=..80,limit=1,sort=nearest] feet run tp @s ^ ^ ^2.35
execute as @e[type=#rb:air_repeller_heavy,tag=!PVEDefender,tag=!SECAllianceAid,distance=..64] at @s facing entity @e[tag=PVEAirRepellerCore,distance=..80,limit=1,sort=nearest] feet run tp @s ^ ^ ^2.82
execute as @e[type=#rb:air_repeller_burning,tag=!PVEDefender,tag=!SECAllianceAid,distance=..50] at @s facing entity @e[tag=PVEAirRepellerCore,distance=..64,limit=1,sort=nearest] feet run tp @s ^ ^ ^3.17
execute as @e[type=#rb:air_repeller_phantom,tag=!PVEDefender,tag=!SECAllianceAid,distance=..64] at @s facing entity @e[tag=PVEAirRepellerCore,distance=..80,limit=1,sort=nearest] feet run tp @s ^ ^ ^3.41
execute as @e[type=#rb:air_repeller_light,tag=!PVEDefender,tag=!SECAllianceAid,distance=..50] at @s facing entity @e[tag=PVEAirRepellerCore,distance=..64,limit=1,sort=nearest] feet run tp @s ^ ^ ^3.64
