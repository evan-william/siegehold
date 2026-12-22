# Normal waves fill toward the cap one mob per tick. This keeps TPS stable and makes the
# displayed cap the real wave target instead of merely a post-spawn ceiling.
scoreboard players set #SpawnQueueActive PVE 1
scoreboard players set #SpawnQueuePhase PVE 0
scoreboard players set #SpawnQueueStage PVE 1
scoreboard players set #SpawnQueueDispatch PVE 0
scoreboard players set #RecruitRaidCount PVE 0
scoreboard players set #SideSpawnDCount PVE 0
scoreboard players set #SideExtraSpawnCount PVE 0
scoreboard players set #FlankerExtraSpawnCount PVE 0
execute if score #Wave PVE matches 7.. if predicate rb:chance_8 run function rb:pve/waves/spawn_ice_spider
