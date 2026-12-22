# Keep the normal wave table, but clamp base total cap to 100 before extra/event caps are added.
scoreboard players operation #EnemyCap PVE = #MainEnemyCap PVE
scoreboard players operation #EnemyCap PVE += #SideEnemyCap PVE
execute if score #EnemyCap PVE matches 101.. run scoreboard players operation #MainEnemyCap PVE = #Hundred PVE
execute if score #EnemyCap PVE matches 101.. run scoreboard players operation #MainEnemyCap PVE -= #SideEnemyCap PVE
execute if score #MainEnemyCap PVE matches ..0 run scoreboard players set #MainEnemyCap PVE 1
