scoreboard players set #FlankerExtraSpawnCount PVE 0
execute if score #Wave PVE matches 5.. as @e[type=armor_stand,tag=PVEFlankerExtraSpawn] run scoreboard players add #FlankerExtraSpawnCount PVE 6
execute if score #FlankerExtraSpawnCount PVE matches 1.. as @e[type=armor_stand,tag=PVEFlankerExtraSpawn,limit=1] at @s run function rb:pve/waves/spawn_flanker_extra_loop
