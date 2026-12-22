scoreboard players set #MutantSpawnedThisCall PVE 0
scoreboard players set #MutantPick PVE 1
execute if score #Wave PVE matches 10.. if predicate rb:chance_50 run scoreboard players set #MutantPick PVE 2
execute if score #Wave PVE matches 10.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 3
execute if score #Wave PVE matches 10.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 4
execute if score #Wave PVE matches 23.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 5
execute if score #Wave PVE matches 26.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 6
execute if score #Wave PVE matches 28.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 7
execute if score #Wave PVE matches 31.. if predicate rb:chance_25 run scoreboard players set #MutantPick PVE 8
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 1 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_zombie_villager ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutantMore"],CustomName:'{"text":"Mutant Zombie Villager","color":"dark_green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 1 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 1 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 2 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutantstray ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEMutantMore"],CustomName:'{"text":"Mutant Stray","color":"aqua"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 2 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 2 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 3 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_bogged ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEMutantMore"],CustomName:'{"text":"Mutant Bogged","color":"dark_green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 3 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 3 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 4 if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_drowned ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutantMore"],CustomName:'{"text":"Mutant Drowned","color":"dark_aqua"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 4 if score #Wave PVE matches 10.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 4 if score #Wave PVE matches 10.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 5 if score #Wave PVE matches 23.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_zombified_piglin ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutantMore"],CustomName:'{"text":"Mutant Zombified Piglin","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 5 if score #Wave PVE matches 23.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 5 if score #Wave PVE matches 23.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 6 if score #Wave PVE matches 26.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_sniffer ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutantMore"],CustomName:'{"text":"Mutant Sniffer","color":"yellow"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 6 if score #Wave PVE matches 26.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 6 if score #Wave PVE matches 26.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 7 if score #Wave PVE matches 28.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_zoglin ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutantMore"],CustomName:'{"text":"Mutant Zoglin","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 7 if score #Wave PVE matches 28.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 7 if score #Wave PVE matches 28.. run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 8 if score #Wave PVE matches 31.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon themutantmobsmod:mutant_strider ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEMutantMore"],CustomName:'{"text":"Mutant Strider","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE if score #MutantPick PVE matches 8 if score #Wave PVE matches 31.. run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantPick PVE matches 8 if score #Wave PVE matches 31.. run scoreboard players set #MutantSpawnedThisCall PVE 1
