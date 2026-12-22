scoreboard players operation #GateDamage PVE = #GateStart PVE
scoreboard players operation #GateDamage PVE -= Gate GateTracker
execute if score #GateDamage PVE matches ..-1 run scoreboard players set #GateDamage PVE 0
scoreboard players operation #SideGateDamage PVE = #SideGateStart PVE
scoreboard players operation #SideGateDamage PVE -= SideGate GateTracker
execute if score #SideGateDamage PVE matches ..-1 run scoreboard players set #SideGateDamage PVE 0
scoreboard players operation #TotalGateDamage PVE = #GateDamage PVE
scoreboard players operation #TotalGateDamage PVE += #SideGateDamage PVE

scoreboard players set #KingNow PVE 0
execute as @e[tag=PVEKing,limit=1,sort=nearest] store result score #KingNow PVE run data get entity @s Health
scoreboard players operation #KingDamage PVE = #KingStart PVE
scoreboard players operation #KingDamage PVE -= #KingNow PVE
execute if score #KingDamage PVE matches ..-1 run scoreboard players set #KingDamage PVE 0

scoreboard players set #TotalWaveKills PVE 0
execute as @a[team=Defender] run scoreboard players operation #TotalWaveKills PVE += @s PVE_WaveKills
scoreboard players set #TopWaveKills PVE 0
execute as @a[team=Defender] if score @s PVE_WaveKills > #TopWaveKills PVE run scoreboard players operation #TopWaveKills PVE = @s PVE_WaveKills
scoreboard players set #LastWallActive PVE 0
execute if score #KingNow PVE matches 1..35 run scoreboard players set #LastWallActive PVE 1
execute if score Gate GateTracker matches 1..250 run scoreboard players set #LastWallActive PVE 1
execute if score SideGate GateTracker matches 1..180 run scoreboard players set #LastWallActive PVE 1

execute if score #GateBreachedStart PVE matches 0 if score #GateBreached PVE matches 1.. run tellraw @a [{"text":"[Breach Warning] ","color":"dark_red","bold":true},{"text":"One gate fell this wave. The enemy now knows the way in.","color":"red"}]
execute if score #SideGateBreachedStart PVE matches 0 if score #SideGateBreached PVE matches 1.. run tellraw @a [{"text":"[Breach Warning] ","color":"dark_red","bold":true},{"text":"One gate fell this wave. The enemy now knows the way in.","color":"red"}]

scoreboard players set #DefenseReportDone PVE 0
execute if score #TotalGateDamage PVE matches 250.. run scoreboard players set #DefenseReportDone PVE 1
execute if score #GateDamage PVE matches 250.. run scoreboard players set #DefenseReportDone PVE 1
execute if score #SideGateDamage PVE matches 250.. run scoreboard players set #DefenseReportDone PVE 1
execute if score #DefenseReportDone PVE matches 1 run tellraw @a [{"text":"[Poor Defense] ","color":"dark_red","bold":true},{"text":"The gates took a beating. Tighten the line before the next horn.","color":"red"}]
execute if score #DefenseReportDone PVE matches 1 run scoreboard players set #RallyNextWave PVE 1
execute if score #GateBreached PVE matches 1.. run scoreboard players set #DefenseReportDone PVE 1
execute if score #SideGateBreached PVE matches 1.. run scoreboard players set #DefenseReportDone PVE 1
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 0 run tellraw @a [{"text":"[Perfect Defense] ","color":"aqua","bold":true},{"text":"Not a single plank gave way. The castle stood untouched. +20 emerald each.","color":"gray"}]
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 0 run function rb:pve/rewards/team_bonus_20
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 0 run scoreboard players set #DefenseReportDone PVE 1
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 1..50 run tellraw @a [{"text":"[Magnificent Defense] ","color":"green","bold":true},{"text":"The line bent, but barely. Gate damage stayed under 50. +15 emerald each.","color":"gray"}]
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 1..50 run function rb:pve/rewards/team_bonus_15
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 1..50 run scoreboard players set #DefenseReportDone PVE 1
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 51..125 run tellraw @a [{"text":"[Solid Defense] ","color":"yellow","bold":true},{"text":"The gates held with scratches, not scars. +8 emerald each.","color":"gray"}]
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 51..125 run function rb:pve/rewards/team_bonus_8
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 51..125 run scoreboard players set #DefenseReportDone PVE 1
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 126..249 run tellraw @a [{"text":"[Shaken Defense] ","color":"gold","bold":true},{"text":"The walls held, but the next horn will remember those cracks.","color":"gray"}]
execute if score #DefenseReportDone PVE matches 0 if score #TotalGateDamage PVE matches 126..249 run scoreboard players set #DefenseReportDone PVE 1

execute if score #KingStart PVE matches 1.. if score #KingDamage PVE matches 0 run tellraw @a [{"text":"[King Untouched] ","color":"gold","bold":true},{"text":"The crown never felt enemy steel. +2 emerald each.","color":"yellow"}]
execute if score #KingStart PVE matches 1.. if score #KingDamage PVE matches 0 run function rb:pve/rewards/team_bonus_2
execute if score #WavePlayerDeaths PVE matches 0 run tellraw @a [{"text":"[No Defender Deaths] ","color":"green","bold":true},{"text":"Every player defender lived to hear the horn. +6 emerald each.","color":"gray"}]
execute if score #WavePlayerDeaths PVE matches 0 run function rb:pve/rewards/team_bonus_6
execute if score #WaveTicks PVE_Timer matches ..600 run tellraw @a [{"text":"[Fast Clear] ","color":"aqua","bold":true},{"text":"The wave broke in under 30 seconds. +8 emerald each.","color":"gray"}]
execute if score #WaveTicks PVE_Timer matches ..600 run function rb:pve/rewards/team_bonus_8
scoreboard players set #HoldBreachPaid PVE 0
execute if score #GateBreached PVE matches 1.. if score #KingStart PVE matches 1.. if score #KingDamage PVE matches 0 run scoreboard players set #HoldBreachPaid PVE 1
execute if score #SideGateBreached PVE matches 1.. if score #KingStart PVE matches 1.. if score #KingDamage PVE matches 0 run scoreboard players set #HoldBreachPaid PVE 1
execute if score #HoldBreachPaid PVE matches 1 run tellraw @a [{"text":"[Hold The Breach] ","color":"yellow","bold":true},{"text":"A gate was open, but the king was never touched. +8 emerald each.","color":"gray"}]
execute if score #HoldBreachPaid PVE matches 1 run function rb:pve/rewards/team_bonus_8
execute if score #KingNow PVE matches 1..35 if score #CrownSavedCooldown PVE matches 0 run title @a[team=Defender] times 5 60 20
execute if score #KingNow PVE matches 1..35 if score #CrownSavedCooldown PVE matches 0 run title @a[team=Defender] title {"text":"CROWN SAVED","color":"gold","bold":true}
execute if score #KingNow PVE matches 1..35 if score #CrownSavedCooldown PVE matches 0 run title @a[team=Defender] subtitle {"text":"The king lives by a thread.","color":"red"}
execute if score #KingNow PVE matches 1..35 if score #CrownSavedCooldown PVE matches 0 run tellraw @a [{"text":"[Crown Saved] ","color":"gold","bold":true},{"text":"The king lives by a thread. +4 emerald each.","color":"red"}]
execute if score #KingNow PVE matches 1..35 if score #CrownSavedCooldown PVE matches 0 run function rb:pve/rewards/team_bonus_4
execute if score #KingNow PVE matches 1..35 if score #CrownSavedCooldown PVE matches 0 run scoreboard players set #CrownSavedCooldown PVE 3

execute as @a[team=Defender] run function rb:pve/rewards/player_accolades
