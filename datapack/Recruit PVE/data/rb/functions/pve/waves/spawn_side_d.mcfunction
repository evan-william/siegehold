scoreboard players set #SideSpawnDCount PVE 7
execute if score #SideBaseEnemyCap PVE matches 1.. run scoreboard players operation #SideSpawnDCount PVE = #SideBaseEnemyCap PVE
execute store result score #SideEnemyCount PVE run execute if entity @e[tag=PVEEnemy,tag=PVESideEnemy]
scoreboard players operation #SideSpawnDCount PVE -= #SideEnemyCount PVE
execute unless entity @e[type=armor_stand,tag=PVEEnemySpawnD,limit=1] run scoreboard players set #SideSpawnDCount PVE 0
execute if score #SideSpawnDCount PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnD,limit=1] run function rb:pve/waves/spawn_side_d_loop
