# Staggered generators run before presence checks so newly spawned units are counted immediately.
function rb:pve/waves/ancient_golems/adopt_descendants
execute if score #SpawnQueueActive PVE matches 1 if score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/spawn_loop
execute if score #SpawnQueueActive PVE matches 1 unless score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/spawn_queue/tick
execute if score #SideSpawnDCount PVE matches 1.. run function rb:pve/waves/spawn_side_d_loop
execute if score #SideExtraSpawnCount PVE matches 1.. as @e[type=armor_stand,tag=PVESideExtraSpawn,limit=1] at @s run function rb:pve/waves/spawn_side_extra_loop
execute if score #FlankerExtraSpawnCount PVE matches 1.. as @e[type=armor_stand,tag=PVEFlankerExtraSpawn,limit=1] at @s run function rb:pve/waves/spawn_flanker_extra_loop
execute store success score #EnemyPresent PVE if entity @e[tag=PVEEnemy,limit=1]
execute if score #EnemyPresent PVE matches 1 run scoreboard players add #WaveTicks PVE_Timer 1
execute if score #SpawnQueueActive PVE matches 0 if score #EnemyPresent PVE matches 0 run scoreboard players remove #NextWave PVE 1
execute if score #SpawnQueueActive PVE matches 0 if score #EnemyPresent PVE matches 0 if score #NextWave PVE matches 60 run function rb:pve/waves/countdown_3
execute if score #SpawnQueueActive PVE matches 0 if score #EnemyPresent PVE matches 0 if score #NextWave PVE matches 40 run function rb:pve/waves/countdown_2
execute if score #SpawnQueueActive PVE matches 0 if score #EnemyPresent PVE matches 0 if score #NextWave PVE matches 20 run function rb:pve/waves/countdown_1
scoreboard players add #CapTimer PVE_Timer 1
execute if score #CapTimer PVE_Timer matches 100.. run function rb:pve/waves/cap_enemies
execute if score #CapTimer PVE_Timer matches 100.. run scoreboard players set #CapTimer PVE_Timer 0
execute if score #SpawnQueueActive PVE matches 0 if score #Active PVE matches 1 if score #EnemyPresent PVE matches 0 if score #Wave PVE matches 1.. if score #WaveRewarded PVE matches 0 run function rb:pve/rewards/wave_clear
execute if score #SpawnQueueActive PVE matches 0 if score #EnemyPresent PVE matches 0 if score #NextWave PVE matches ..0 run function rb:pve/waves/start_next
execute if score #EnemyPresent PVE matches 1 run scoreboard players set #NextWave PVE 0
scoreboard players add #WaveMaintTick PVE_Timer 1
execute if score #WaveMaintTick PVE_Timer matches 20.. run function rb:pve/waves/maintenance
execute if score #WaveMaintTick PVE_Timer matches 20.. run scoreboard players set #WaveMaintTick PVE_Timer 0
execute if score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/loop
function rb:pve/specialist/battleram_loop

