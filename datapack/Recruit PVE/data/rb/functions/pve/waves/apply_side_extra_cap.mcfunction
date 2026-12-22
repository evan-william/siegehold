scoreboard players set #SideExtraSpawnMarkers PVE 0
scoreboard players set #SideExtraSpawnCap PVE 0
execute as @e[type=armor_stand,tag=PVESideExtraSpawn] run scoreboard players add #SideExtraSpawnMarkers PVE 1
execute as @e[type=armor_stand,tag=PVESideExtraSpawn] run scoreboard players add #SideExtraSpawnCap PVE 8
scoreboard players operation #SideEnemyCap PVE += #SideExtraSpawnCap PVE
scoreboard players set #FlankerExtraSpawnMarkers PVE 0
scoreboard players set #FlankerExtraSpawnCap PVE 0
execute if score #Wave PVE matches 5.. as @e[type=armor_stand,tag=PVEFlankerExtraSpawn] run scoreboard players add #FlankerExtraSpawnMarkers PVE 1
execute if score #Wave PVE matches 5.. as @e[type=armor_stand,tag=PVEFlankerExtraSpawn] run scoreboard players add #FlankerExtraSpawnCap PVE 6
scoreboard players operation #MainEnemyCap PVE += #FlankerExtraSpawnCap PVE
