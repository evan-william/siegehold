scoreboard players reset #ResumeOnJoin PVE
function rb:pve/music/stop
function rb:pve/events/cancel_roll
siegeeventcard reset
scoreboard players set #Active PVE 0
scoreboard players set #SpawnQueueActive PVE 0
scoreboard players set #SpawnQueuePhase PVE 0
scoreboard players set #SpawnQueueStage PVE 0
scoreboard players set #RecruitRaidCount PVE 0
scoreboard players set #SideSpawnDCount PVE 0
scoreboard players set #SideExtraSpawnCount PVE 0
scoreboard players set #FlankerExtraSpawnCount PVE 0
scoreboard players set #EventTimer RB_Event 0
scoreboard players set #RecruitRaidDryWaves PVE 0
scoreboard players set #Wave PVE 0
scoreboard players set #NextWave PVE 100
scoreboard players set #TeamEmeralds PVE_Bank 0
scoreboard players set #Threat PVE 0
scoreboard players set #KingStatus PVE 0
scoreboard players set #Enemies PVE 0
scoreboard players set #Alive PVE 0
scoreboard players set #GateBreached PVE 0
scoreboard players set #SideGateBreached PVE 0
scoreboard players set #LureTimer PVE_Timer 0
scoreboard players set #GateHandoffTick PVE_Timer 0
scoreboard players set #SideGateHandoffTick PVE_Timer 0
scoreboard players set #GateRespawnDelay PVE_Timer 0
scoreboard players set #SideGateRespawnDelay PVE_Timer 0
scoreboard players set #AutoSellTimer PVE_Timer 0
tag @a remove PVEDead
tag @a remove PVEReviveTarget
scoreboard players set @a PVE_MobKills 0
scoreboard players set @a PVE_WaveKills 0
scoreboard players set @a PVE_KillStart 0
scoreboard players set @a PVE_Deaths 0
scoreboard players set @a PVE_DeathsSeen 0
scoreboard players set @a PVE_DeathTotal 0
scoreboard players set @a PVE_Revives 0
scoreboard players set @a PVE_EmeraldSpent 0
scoreboard players set @a PVE_EmeraldGained 0
kill @e[tag=PVEEnemy]
kill @e[tag=PVELureSnowball]
kill @e[tag=PVEEnemyProjectile]
kill @e[type=item,tag=PVEAutoSellPayout]
team join Defender @a
team join Defender @e[tag=PVEDefender]
team join Defender @e[tag=PVEKing]
team join Defender @e[tag=PVEGate]
team join Defender @e[tag=PVEGateLure]
team join Defender @e[tag=PVESideGate]
team join Defender @e[tag=PVESideGateLure]
team join Attacker @e[tag=PVEEnemy]
scoreboard players set Gate GateTracker 1000
scoreboard players set SideGate GateTracker 750
execute as @e[tag=PVEGate,limit=1] run data merge entity @s {Health:1000f,Invisible:1b,CustomNameVisible:0b,Silent:1b,NoAI:1b}
execute as @e[tag=PVESideGate,limit=1] run data merge entity @s {Health:750f,Invisible:1b,CustomNameVisible:0b,Silent:1b,NoAI:1b}
psbossbar set rb:pve_gate players @a
psbossbar set rb:pve_gate visible true
scoreboard players reset #AdminRare PVE
scoreboard players reset #AdminNextEvent RB_Event
scoreboard players reset #AdminDispatchEvent RB_Event
kill @e[tag=PVERaidArtilleryHull]
kill @e[tag=PVERaidArtilleryPiece]
kill @e[tag=PVERaidCommandRune]
kill @e[tag=PVEWarbrandSiegeVehicle]
kill @e[tag=PVERaidHwachaBolt]
