scoreboard players set #SideExtraSpawnCount PVE 0
execute as @e[type=armor_stand,tag=PVESideExtraSpawn] run scoreboard players add #SideExtraSpawnCount PVE 8
execute if score #SideExtraSpawnCount PVE matches 1.. as @e[type=armor_stand,tag=PVESideExtraSpawn,limit=1] at @s run function rb:pve/waves/spawn_side_extra_loop
