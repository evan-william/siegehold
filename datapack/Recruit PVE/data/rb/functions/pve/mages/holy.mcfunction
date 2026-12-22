execute at @e[tag=PVEHolyMage,scores={Cooldown=160..}] run scoreboard players set @e[tag=PVEDefender,distance=0.1..12,limit=5,sort=random] PVE_MageTarget 1
execute as @e[tag=PVEHolyMage,scores={Cooldown=160..}] at @s if entity @e[tag=PVEDefender,distance=0.1..12] run scoreboard players set @s Cooldown 0
execute at @e[scores={PVE_MageTarget=1}] run particle minecraft:end_rod ~ ~2.2 ~ 0.25 1.2 0.25 0 35 normal
execute at @e[scores={PVE_MageTarget=1}] run particle minecraft:happy_villager ~ ~1 ~ 0.4 0.4 0.4 0 12 normal
effect give @e[scores={PVE_MageTarget=1}] minecraft:regeneration 5 1 true
effect give @e[scores={PVE_MageTarget=1}] minecraft:absorption 8 0 true
execute at @e[scores={PVE_MageTarget=1}] run playsound minecraft:block.beacon.activate master @a[distance=..45] ~ ~ ~ 0.9 1.6
scoreboard players reset @e[scores={PVE_MageTarget=1}] PVE_MageTarget