scoreboard players set #MutantSpawnedThisCall PVE 0
scoreboard players set #MutantPick PVE 1
execute if score #Wave PVE matches 10.. if predicate rb:chance_50 run scoreboard players set #MutantPick PVE 2
execute if score #Wave PVE matches 10.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 3
execute if score #Wave PVE matches 10.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 4
execute if score #Wave PVE matches 13.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 5
execute if score #Wave PVE matches 16.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 6
execute if score #Wave PVE matches 21.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 7
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 1 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:mutant_zombie ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutant"],CustomName:'{"text":"Mutant Zombie","color":"dark_green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 1 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 1 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 2 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:mutant_skeleton ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEMutant"],CustomName:'{"text":"Mutant Skeleton","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 2 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 2 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 3 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:mutant_creeper ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutant"],CustomName:'{"text":"Mutant Creeper","color":"green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 3 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 3 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 4 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:spider_pig ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEMutant"],CustomName:'{"text":"Spider Pig","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 4 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 4 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 5 if score #Wave PVE matches 51.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:mutant_enderman ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEMutant"],CustomName:'{"text":"Mutant Enderman","color":"dark_purple"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 5 if score #Wave PVE matches 13.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 5 if score #Wave PVE matches 13.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 6 if score #Wave PVE matches 16.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:creeper_minion ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEMutant"],CustomName:'{"text":"Creeper Minion","color":"green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 6 if score #Wave PVE matches 16.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 6 if score #Wave PVE matches 16.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 7 if score #Wave PVE matches 21.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mutantmonsters:mutant_snow_golem ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEMutant"],CustomName:'{"text":"Mutant Snow Golem","color":"aqua"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 7 if score #Wave PVE matches 21.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 7 if score #Wave PVE matches 21.. run scoreboard players set #MutantSpawnedThisCall PVE 1
