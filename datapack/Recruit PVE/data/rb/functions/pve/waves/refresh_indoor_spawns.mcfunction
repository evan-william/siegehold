tag @e[type=armor_stand,tag=PVEEnemySpawnA,tag=!PVEEnemySpawnAIndoor] add PVEEnemySpawnAOutdoor
tag @e[type=armor_stand,tag=PVEEnemySpawnB,tag=!PVEEnemySpawnBIndoor] add PVEEnemySpawnBOutdoor
tag @e[type=armor_stand,tag=PVEEnemySpawnC,tag=!PVEEnemySpawnCIndoor,tag=!PVERecruitRaidNativeC] add PVEEnemySpawnCOutdoor
tag @e[type=armor_stand,tag=PVEEnemySpawnD,tag=!PVEEnemySpawnDIndoor] add PVEEnemySpawnDOutdoor
tag @e[type=armor_stand,tag=PVEEnemySpawnAOutdoor] add PVEEnemySpawnA
tag @e[type=armor_stand,tag=PVEEnemySpawnBOutdoor] add PVEEnemySpawnB
tag @e[type=armor_stand,tag=PVEEnemySpawnCOutdoor] add PVEEnemySpawnC
tag @e[type=armor_stand,tag=PVEEnemySpawnDOutdoor] add PVEEnemySpawnD
tag @e[type=armor_stand,tag=PVEEnemySpawnAOutdoor] add PVEEnemySpawn
tag @e[type=armor_stand,tag=PVEEnemySpawnBOutdoor] add PVEEnemySpawn
tag @e[type=armor_stand,tag=PVEEnemySpawnCOutdoor] add PVEEnemySpawn
tag @e[type=armor_stand,tag=PVEEnemySpawnAIndoor] remove PVEEnemySpawnA
tag @e[type=armor_stand,tag=PVEEnemySpawnBIndoor] remove PVEEnemySpawnB
tag @e[type=armor_stand,tag=PVEEnemySpawnCIndoor] remove PVEEnemySpawnC
tag @e[type=armor_stand,tag=PVEEnemySpawnDIndoor] remove PVEEnemySpawnD
tag @e[type=armor_stand,tag=PVEEnemySpawnIndoor] remove PVEEnemySpawn
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnAIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnAOutdoor] remove PVEEnemySpawnA
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnAIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnAOutdoor] remove PVEEnemySpawn
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnAIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnAIndoor] add PVEEnemySpawnA
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnAIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnAIndoor] add PVEEnemySpawn
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnBIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnBOutdoor] remove PVEEnemySpawnB
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnBIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnBOutdoor] remove PVEEnemySpawn
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnBIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnBIndoor] add PVEEnemySpawnB
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnBIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnBIndoor] add PVEEnemySpawn
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnCIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnCOutdoor] remove PVEEnemySpawnC
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnCIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnCOutdoor] remove PVEEnemySpawn
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnCIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnCIndoor] add PVEEnemySpawnC
execute if score #GateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnCIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnCIndoor] add PVEEnemySpawn
execute if score #SideGateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnDIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnDOutdoor] remove PVEEnemySpawnD
execute if score #SideGateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnDIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnDOutdoor] remove PVEEnemySpawn
execute if score #SideGateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnDIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnDIndoor] add PVEEnemySpawnD
execute if score #SideGateBreached PVE matches 1.. if entity @e[type=armor_stand,tag=PVEEnemySpawnDIndoor,limit=1] run tag @e[type=armor_stand,tag=PVEEnemySpawnDIndoor] add PVEEnemySpawn
