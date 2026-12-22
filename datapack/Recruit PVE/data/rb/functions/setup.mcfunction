scoreboard objectives add RB_Left minecraft.custom:minecraft.leave_game
scoreboard objectives add RB_SeenLeave dummy
scoreboard objectives add PVE dummy
scoreboard objectives add PVE_Timer dummy
scoreboard objectives add PVE_Bank dummy
scoreboard objectives add PVE_Buy dummy
scoreboard objectives add PVE_Payout dummy
scoreboard objectives add PVE_Path dummy
scoreboard objectives add RB_Event dummy
scoreboard objectives add RB_EventInterval dummy
scoreboard objectives add RB_EventEnabled dummy
scoreboard objectives add PVE_MobKills minecraft.custom:minecraft.mob_kills
scoreboard objectives add PVE_EmeraldGained dummy
scoreboard objectives add PVE_EmeraldSpent dummy
scoreboard objectives add PVE_Revives dummy
scoreboard objectives add PVE_DeathTotal dummy
scoreboard objectives add PVE_DeathsSeen dummy
scoreboard objectives add PVE_Deaths minecraft.custom:minecraft.deaths
scoreboard objectives add PVE_DeathStart dummy
scoreboard objectives add PVE_KillStart dummy
scoreboard objectives add PVE_WaveKills dummy
scoreboard objectives add GateTracker dummy
scoreboard objectives add Cooldown dummy
scoreboard objectives add RNG dummy
scoreboard objectives add PVE_MageTarget dummy
scoreboard objectives add PVE_DeathMage dummy
scoreboard objectives add PVE_DeathCurse dummy
scoreboard objectives add PVE_PortalCD dummy
scoreboard objectives modify PVE displayname {"text":"SIEGE PVE","color":"gold","bold":true}
scoreboard objectives setdisplay sidebar PVE

gamerule maxEntityCramming 0
gamerule mobGriefing false
gamerule doFireTick false

team add Defender
team modify Defender color blue
team modify Defender friendlyFire false
team modify Defender seeFriendlyInvisibles true
team add Attacker
team modify Attacker color red
team modify Attacker friendlyFire false
team add Neutral
team modify Neutral color green
team modify Neutral friendlyFire false
team modify Neutral seeFriendlyInvisibles true

scoreboard players set #Active PVE 0
scoreboard players set #Wave PVE 0
scoreboard players set #MaxWave PVE 100
scoreboard players set #NextWave PVE 0
scoreboard players set #Alive PVE 0
scoreboard players set #Enemies PVE 0
scoreboard players set #Threat PVE 0
scoreboard players set #Ten PVE 10
scoreboard players set #Hundred PVE 100
scoreboard players set #Six PVE 6
scoreboard players set #Four PVE 4
scoreboard players set #Three PVE 3
scoreboard players set #Two PVE 2
scoreboard players set #Nine PVE 9
scoreboard players set #Difficulty PVE 2
scoreboard players set Difficulty PVE 2
scoreboard players set EnemyCap PVE 65
scoreboard players set #WaveRewarded PVE 1
scoreboard players set #WaveReward PVE 0
scoreboard players set #WaveTicks PVE_Timer 0
scoreboard players set #WavePlayerDeaths PVE 0
scoreboard players set #GateStart PVE 0
scoreboard players set #SideGateStart PVE 0
scoreboard players set #KingStart PVE 0
scoreboard players set #KingNow PVE 0
scoreboard players set #GateDamage PVE 0
scoreboard players set #SideGateDamage PVE 0
scoreboard players set #TotalGateDamage PVE 0
scoreboard players set #KingDamage PVE 0
scoreboard players set #GateBreachedStart PVE 0
scoreboard players set #SideGateBreachedStart PVE 0
scoreboard players set #DefenseReportDone PVE 0
scoreboard players set #HoldBreachPaid PVE 0
scoreboard players set #RallyNextWave PVE 0
scoreboard players set #CrownSavedCooldown PVE 0
scoreboard players set #TotalWaveKills PVE 0
scoreboard players set #TopWaveKills PVE 0
scoreboard players set #KillPct PVE 0
scoreboard players set #AccoladeClaimed PVE 0
scoreboard players set #LastWallActive PVE 0
scoreboard players set #100 RNG 100
scoreboard players set #-1 RNG -1
scoreboard players set #KingStatus PVE 0
scoreboard players set #MusicMode PVE 0
scoreboard players set #TeamEmeralds PVE_Bank 0
scoreboard players set #SpawnPick PVE 0
scoreboard players set #ReinforcementPick RNG 0
scoreboard players set #MusicPick RNG 0
scoreboard players set #BossMusicPick RNG 0
scoreboard players set #RecruitRaidActive PVE 0
scoreboard players set #RecruitRaidFaction PVE 0
scoreboard players set #RecruitRaidPool PVE 0
scoreboard players set #RecruitRaidSpawnLane PVE 0
scoreboard players set #RecruitRaidCount PVE 0
scoreboard players set #RecruitRaidCap PVE 0
scoreboard players reset RaidCap PVE
scoreboard players set #RecruitRaidWeakPick RNG 0
scoreboard players set #RecruitRaidMusicPick RNG 0
scoreboard players set #RecruitRaidJapaneseMusicPick RNG 0
scoreboard players set #SpecialMobsCommonPick RNG 0
scoreboard players set #SpecialMobsMidPick RNG 0
scoreboard players set #SpecialMobsFlyingPick RNG 0
scoreboard players set #SpecialMobsHeavyPick RNG 0
scoreboard players set #BornChaosPick RNG 0
scoreboard players set #EnemyExpansionPick RNG 0
scoreboard players set #IceFirePick RNG 0
scoreboard players set #IronsSpellsPick RNG 0
scoreboard players set #MonsterPlusPick RNG 0
scoreboard players set #MowziePick RNG 0
scoreboard players set #KnightlyPick RNG 0
scoreboard players set #TakesPillagePick RNG 0
scoreboard players set #CommonVarietyPick RNG 0
scoreboard players set #EarlyModdedPick RNG 0
scoreboard players set #WaveBudget PVE 0
scoreboard players set #GateAttackTick PVE_Timer 0
scoreboard players set #GateBreached PVE 0
scoreboard players set #PVEHudTimer PVE_Timer 0
scoreboard players set #AutoSellTimer PVE_Timer 0
scoreboard players set #AutoSellRate PVE 16
scoreboard players set #AutoSellSlot PVE 0
scoreboard players set #AutoSellTotal PVE 0
scoreboard players set #AutoSellPay PVE 0
scoreboard players set #LureTimer PVE_Timer 0
scoreboard players set #GateRespawnDelay PVE_Timer 0
scoreboard players set #SideGateRespawnDelay PVE_Timer 0
scoreboard players set #AtmosphereTimer PVE_Timer 0
scoreboard players set #FearTimer PVE_Timer 0
scoreboard players set #MusicTimer PVE_Timer 0
scoreboard players set #CapTimer PVE_Timer 0
scoreboard players set #SpawnQueueActive PVE 0
scoreboard players set #SpawnQueuePhase PVE 0
scoreboard players set #SpawnQueueStage PVE 0
scoreboard players set #SpawnQueueDispatch PVE 0
scoreboard players set #SpawnTier PVE 0
scoreboard players set #SpawnTierTarget PVE 0
scoreboard players set #SideSpawnDCount PVE 0
scoreboard players set #SideExtraSpawnCount PVE 0
scoreboard players set #FlankerExtraSpawnCount PVE 0
scoreboard players reset @e PVE_PortalCD
scoreboard players set #EventTimer RB_Event 0
scoreboard players set #EventRolling RB_Event 0
scoreboard players set #EventPick RB_Event 0
scoreboard players set #EventSpawn RB_Event 0
scoreboard players set #EventSide RB_Event 1
scoreboard players set #EventInterval RB_EventInterval 18000
scoreboard players set #RecruitRaidDryWaves PVE 0
scoreboard players set #EventEnabled RB_EventEnabled 1
scoreboard players set #PathA PVE_Path 0
scoreboard players set #PathB PVE_Path 0
scoreboard players set #PathC PVE_Path 0
scoreboard players set Gate GateTracker 0
scoreboard players set SideGate GateTracker 0

scoreboard players set Wave PVE 0
scoreboard players set MaxWave PVE 100
scoreboard players set GateHP PVE 0
scoreboard players set SideGateHP PVE 0
scoreboard players set Emeralds PVE 0
scoreboard players set Alive PVE 0
scoreboard players set Enemies PVE 0
scoreboard players set NextWave PVE 0
scoreboard players set Threat PVE 0
scoreboard players set King PVE 0
scoreboard objectives setdisplay sidebar PVE

psbossbar add rb:pve_gate {"text":"Castle Gate","color":"aqua","bold":true}
psbossbar set rb:pve_gate max 1000
psbossbar set rb:pve_gate marks 10
psbossbar set rb:pve_gate left_color 3368703
psbossbar set rb:pve_gate value_score Gate GateTracker
psbossbar set rb:pve_gate clear_players
psbossbar set rb:pve_gate visible false

function rb:pve/hud
scoreboard objectives setdisplay sidebar PVE
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Setup complete. Use ","color":"gray"},{"text":"/function rb:rbsetup","color":"green"},{"text":" for setup tools or ","color":"gray"},{"text":"/function rb:start_game_guide","color":"green"},{"text":" for the guide.","color":"gray"}]

