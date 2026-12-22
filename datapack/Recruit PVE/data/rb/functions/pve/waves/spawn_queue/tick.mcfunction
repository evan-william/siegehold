# Recount before every admission. Exactly one main-lane mob is requested per tick.
execute store result score #MainEnemyCount PVE run execute if entity @e[tag=PVEEnemy,tag=!PVERaidExtraBudget,tag=!SECOldWave,tag=!PVESideEnemy]
execute store result score #SideEnemyCount PVE run execute if entity @e[tag=PVEEnemy,tag=!PVERaidExtraBudget,tag=!SECOldWave,tag=PVESideEnemy]

# Fill the main lane from all curated reference families. Bosses/specialists are separate rare stages.
execute if score #MainEnemyCount PVE < #MainEnemyCap PVE run function rb:pve/waves/spawn_fill/roll

# Start side lanes once, then their existing loops admit one unit per tick.
execute if score #SpawnQueueStage PVE matches 1 run function rb:pve/waves/spawn_side_d
execute if score #SpawnQueueStage PVE matches 1 run function rb:pve/waves/spawn_side_extra
execute if score #SpawnQueueStage PVE matches 1 if score #Wave PVE matches 5.. run function rb:pve/waves/spawn_flanker_extra
execute if score #SpawnQueueStage PVE matches 1 run scoreboard players set #SpawnQueueStage PVE 2

# Rare content is rolled once per wave after the base lanes have reached their targets.
execute if score #SpawnQueueStage PVE matches 2 if score #MainEnemyCount PVE >= #MainEnemyCap PVE if score #SideSpawnDCount PVE matches ..0 if score #SideExtraSpawnCount PVE matches ..0 if score #FlankerExtraSpawnCount PVE matches ..0 run function rb:pve/waves/spawn_queue/rare
