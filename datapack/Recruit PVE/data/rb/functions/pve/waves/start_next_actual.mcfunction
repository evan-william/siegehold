scoreboard players add #Wave PVE 1
scoreboard players set #WaveRewarded PVE 0
scoreboard players set #WaveTicks PVE_Timer 0
scoreboard players set #WavePlayerDeaths PVE 0
scoreboard players set #DefenseReportDone PVE 0
scoreboard players operation #GateStart PVE = Gate GateTracker
scoreboard players operation #SideGateStart PVE = SideGate GateTracker
scoreboard players operation #GateBreachedStart PVE = #GateBreached PVE
scoreboard players operation #SideGateBreachedStart PVE = #SideGateBreached PVE
scoreboard players set #KingStart PVE 0
execute as @e[tag=PVEKing,limit=1,sort=nearest] store result score #KingStart PVE run data get entity @s Health
execute if score #CrownSavedCooldown PVE matches 1.. run scoreboard players remove #CrownSavedCooldown PVE 1
execute if score #RallyNextWave PVE matches 1.. run title @a[team=Defender] times 5 55 15
execute if score #RallyNextWave PVE matches 1.. run title @a[team=Defender] title {"text":"RALLY BUFF","color":"gold","bold":true}
execute if score #RallyNextWave PVE matches 1.. run title @a[team=Defender] subtitle {"text":"The battered line answers with steel.","color":"yellow"}
execute if score #RallyNextWave PVE matches 1.. run tellraw @a [{"text":"[Rally Buff] ","color":"gold","bold":true},{"text":"Last wave was brutal. Defenders gain Strength III, Resistance I, and Speed I for 20 seconds.","color":"yellow"}]
execute if score #RallyNextWave PVE matches 1.. run effect give @a[team=Defender] minecraft:strength 20 2 true
execute if score #RallyNextWave PVE matches 1.. run effect give @a[team=Defender] minecraft:resistance 20 0 true
execute if score #RallyNextWave PVE matches 1.. run effect give @a[team=Defender] minecraft:speed 20 0 true
execute if score #RallyNextWave PVE matches 1.. as @a[team=Defender] at @s run playsound minecraft:item.trident.thunder master @s ~ ~ ~ 1.5 1.25
execute if score #RallyNextWave PVE matches 1.. run scoreboard players set #RallyNextWave PVE 0
execute as @a[team=Defender] run scoreboard players operation @s PVE_KillStart = @s PVE_MobKills
execute as @a[team=Defender] run scoreboard players set @s PVE_WaveKills 0
execute as @a[team=Defender] run scoreboard players operation @s PVE_DeathStart = @s PVE_DeathTotal
scoreboard players set #MutantWaveCount PVE 0
scoreboard players set #MutantWaveCap PVE 0
execute if score #Wave PVE matches 10..50 run scoreboard players set #MutantWaveCap PVE 1
execute if score #Wave PVE matches 51..75 run scoreboard players set #MutantWaveCap PVE 2
execute if score #Wave PVE matches 76..100 run scoreboard players set #MutantWaveCap PVE 3
scoreboard players set #NextWave PVE 300
scoreboard players operation #WaveBudget PVE = #Wave PVE
scoreboard players add #WaveBudget PVE 3
scoreboard players operation #Threat PVE = #Wave PVE
scoreboard players add #Threat PVE 3
scoreboard players operation #Threat PVE /= #Four PVE
title @a times 5 55 15
title @a title [{"text":"WAVE ","color":"red","bold":true},{"score":{"name":"#Wave","objective":"PVE"},"color":"gold","bold":true},{"text":" / 100","color":"dark_red","bold":true}]
title @a subtitle [{"text":"Threat Level ","color":"gray"},{"score":{"name":"#Threat","objective":"PVE"},"color":"dark_red","bold":true},{"text":" / 25","color":"dark_red"},{"text":" - brace for contact","color":"gray"}]
tellraw @a [{"text":"[Wave ","color":"gold","bold":true},{"score":{"name":"#Wave","objective":"PVE"},"color":"red","bold":true},{"text":"/100] ","color":"gold","bold":true},{"text":"Starting. Threat Level ","color":"gray"},{"score":{"name":"#Threat","objective":"PVE"},"color":"dark_red","bold":true},{"text":"/25","color":"dark_red"},{"text":".","color":"gray"}]
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.9
execute as @a at @s run playsound war_horns:horn_sounds master @s ~ ~ ~ 10000 0.85
execute as @a at @s run playsound war_horns:hornofhope record @s ~ ~ ~ 10000 0.75
execute as @a at @s run playsound minecraft:block.note_block.bass master @s ~ ~ ~ 10000 0.55
execute as @a at @s run playsound minecraft:block.beacon.deactivate master @s ~ ~ ~ 10000 0.75
execute at @a run particle minecraft:flash ~ ~1.6 ~ 0 0 0 0 1 force @a
execute at @a run particle minecraft:ash ~ ~1.5 ~ 9 2 9 0.04 70 force @a
execute at @a run particle minecraft:warped_spore ~ ~1.4 ~ 8 2 8 0.05 70 force @a
execute if score #Threat PVE matches 5.. as @a at @s run playsound war_horns:dwellers master @s ~ ~ ~ 10000 0.9
execute if score #Threat PVE matches 13.. as @a at @s run playsound minecraft:entity.wither.ambient master @s ~ ~ ~ 10000 0.65
execute if score #Threat PVE matches 20.. as @a at @s run playsound war_horns:mordor master @s ~ ~ ~ 10000 0.9
execute if score #Threat PVE matches 5.. run effect give @a[team=Defender] minecraft:resistance 6 0 true
execute if score #Threat PVE matches 13.. run effect give @a[team=Defender] minecraft:absorption 8 1 true
execute if score #Threat PVE matches 20.. run effect give @a[team=Defender] minecraft:glowing 5 0 true
function rb:pve/waves/cap_enemies
function rb:pve/waves/recruit_raid/try_start
function rb:pve/waves/refresh_indoor_spawns
execute if score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/spawn
execute unless score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/spawn_queue/start_normal
execute unless score #RecruitRaidActive PVE matches 1 run function rb:pve/music/wave_start
execute if score #RecruitRaidActive PVE matches 1 run function rb:pve/music/play_recruit_raid
execute if score #AdminNextEvent RB_Event matches 1..325 run function rb:pve/admin/consume_event
