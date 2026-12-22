scoreboard players set #MutantSpawnedThisCall PVE 0
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon themutantmobsmod:mutant_ravager ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss","PVELord","PVERare","PVEEndgameMutant"],CustomName:'{"text":"Mutant Ravager","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE run scoreboard players set #MutantSpawnedThisCall PVE 1
execute if score #MutantWaveCount PVE < #MutantWaveCap PVE run scoreboard players add #MutantWaveCount PVE 1
execute if score #MutantSpawnedThisCall PVE matches 1 run tellraw @a [{"text":"[Endgame Rare] ","color":"dark_red","bold":true},{"text":"A catastrophic mutant threat is attacking Spawn C.","color":"gold"}]
execute if score #MutantSpawnedThisCall PVE matches 1 run playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.55
