tag @e[type=armor_stand,tag=PVEEnemySpawnC] add PVERecruitRaidNativeC
tag @e[type=armor_stand,tag=PVEEnemySpawnC] remove PVEEnemySpawnC
scoreboard players set #RecruitRaidSpawnLane PVE 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidSpawnLane PVE 2
execute if predicate rb:chance_25 run scoreboard players set #RecruitRaidSpawnLane PVE 3
execute if score #RecruitRaidSpawnLane PVE matches 1 run tag @e[type=armor_stand,tag=PVEEnemySpawnA,sort=random,limit=1] add PVEEnemySpawnC
execute if score #RecruitRaidSpawnLane PVE matches 2 run tag @e[type=armor_stand,tag=PVEEnemySpawnB,sort=random,limit=1] add PVEEnemySpawnC
execute if score #RecruitRaidSpawnLane PVE matches 3 run tag @e[type=armor_stand,tag=PVERecruitRaidNativeC,sort=random,limit=1] add PVEEnemySpawnC
execute unless entity @e[type=armor_stand,tag=PVEEnemySpawnC] run tag @e[type=armor_stand,tag=PVERecruitRaidNativeC,sort=random,limit=1] add PVEEnemySpawnC
