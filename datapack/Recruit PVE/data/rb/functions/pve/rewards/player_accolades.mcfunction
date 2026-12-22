scoreboard players set #AccoladeClaimed PVE 0
execute if score @s PVE_WaveKills matches 60.. run tellraw @a [{"text":"[Army Breaker] ","color":"dark_red","bold":true},{"selector":"@s","color":"red","bold":true},{"text":" carved through ","color":"gray"},{"score":{"name":"@s","objective":"PVE_WaveKills"},"color":"gold","bold":true},{"text":" enemies in one wave.","color":"gray"}]
execute if score @s PVE_WaveKills matches 60.. run scoreboard players set #AccoladeClaimed PVE 1
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 40.. run tellraw @a [{"text":"[One-Man Army] ","color":"gold","bold":true},{"selector":"@s","color":"yellow","bold":true},{"text":" held the line alone in spirit.","color":"gray"}]
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 40.. run scoreboard players set #AccoladeClaimed PVE 1
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 25.. run tellraw @a [{"text":"[Gate Reaper] ","color":"dark_purple","bold":true},{"selector":"@s","color":"light_purple","bold":true},{"text":" made the gate a grave marker.","color":"gray"}]
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 25.. run scoreboard players set #AccoladeClaimed PVE 1
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 15.. run tellraw @a [{"text":"[Unstoppable] ","color":"red","bold":true},{"selector":"@s","color":"gold","bold":true},{"text":" refused to slow down.","color":"gray"}]
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 15.. run scoreboard players set #AccoladeClaimed PVE 1
execute if score #AccoladeClaimed PVE matches 0 if score @s PVE_WaveKills matches 10.. run tellraw @a [{"text":"[Rampage] ","color":"yellow","bold":true},{"selector":"@s","color":"gold","bold":true},{"text":" broke ten attackers before the horn cooled.","color":"gray"}]

scoreboard players set #AccoladeClaimed PVE 0
scoreboard players set #KillPct PVE 0
execute if score #TotalWaveKills PVE matches 1.. run scoreboard players operation #KillPct PVE = @s PVE_WaveKills
execute if score #TotalWaveKills PVE matches 1.. run scoreboard players operation #KillPct PVE *= #Hundred PVE
execute if score #TotalWaveKills PVE matches 1.. run scoreboard players operation #KillPct PVE /= #TotalWaveKills PVE
execute if score #KillPct PVE matches 75.. run tellraw @a [{"text":"[Dominating] ","color":"dark_red","bold":true},{"selector":"@s","color":"red","bold":true},{"text":" claimed ","color":"gray"},{"score":{"name":"#KillPct","objective":"PVE"},"color":"gold","bold":true},{"text":"% of the wave kills. +12 emerald.","color":"gray"}]
execute if score #KillPct PVE matches 75.. run give @s minecraft:emerald 12
execute if score #KillPct PVE matches 75.. run scoreboard players add @s PVE_EmeraldGained 12
execute if score #KillPct PVE matches 75.. run scoreboard players set #AccoladeClaimed PVE 1
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 50.. run tellraw @a [{"text":"[War Engine] ","color":"gold","bold":true},{"selector":"@s","color":"yellow","bold":true},{"text":" carried half the butcher's work. +8 emerald.","color":"gray"}]
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 50.. run give @s minecraft:emerald 8
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 50.. run scoreboard players add @s PVE_EmeraldGained 8
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 50.. run scoreboard players set #AccoladeClaimed PVE 1
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 35.. run tellraw @a [{"text":"[Executioner] ","color":"dark_purple","bold":true},{"selector":"@s","color":"light_purple","bold":true},{"text":" ended more than a third of the wave. +5 emerald.","color":"gray"}]
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 35.. run give @s minecraft:emerald 5
execute if score #AccoladeClaimed PVE matches 0 if score #KillPct PVE matches 35.. run scoreboard players add @s PVE_EmeraldGained 5

execute if score @s PVE_WaveKills matches 15.. if score @s PVE_DeathTotal = @s PVE_DeathStart run tellraw @a [{"text":"[Clean Sweep] ","color":"green","bold":true},{"selector":"@s","color":"aqua","bold":true},{"text":" killed 15+ without falling. +5 emerald.","color":"gray"}]
execute if score @s PVE_WaveKills matches 15.. if score @s PVE_DeathTotal = @s PVE_DeathStart run give @s minecraft:emerald 5
execute if score @s PVE_WaveKills matches 15.. if score @s PVE_DeathTotal = @s PVE_DeathStart run scoreboard players add @s PVE_EmeraldGained 5
execute if score #TotalGateDamage PVE matches 250.. if score @s PVE_WaveKills = #TopWaveKills PVE if score @s PVE_WaveKills matches 1.. run tellraw @a [{"text":"[Clutch Defender] ","color":"yellow","bold":true},{"selector":"@s","color":"gold","bold":true},{"text":" killed the most while the gates buckled. +6 emerald.","color":"gray"}]
execute if score #TotalGateDamage PVE matches 250.. if score @s PVE_WaveKills = #TopWaveKills PVE if score @s PVE_WaveKills matches 1.. run give @s minecraft:emerald 6
execute if score #TotalGateDamage PVE matches 250.. if score @s PVE_WaveKills = #TopWaveKills PVE if score @s PVE_WaveKills matches 1.. run scoreboard players add @s PVE_EmeraldGained 6
execute if score #LastWallActive PVE matches 1 if score @s PVE_WaveKills = #TopWaveKills PVE if score @s PVE_WaveKills matches 1.. run tellraw @a [{"text":"[Last Wall] ","color":"dark_red","bold":true},{"selector":"@s","color":"red","bold":true},{"text":" stood highest while the whole defense nearly cracked. +8 emerald.","color":"gray"}]
execute if score #LastWallActive PVE matches 1 if score @s PVE_WaveKills = #TopWaveKills PVE if score @s PVE_WaveKills matches 1.. run give @s minecraft:emerald 8
execute if score #LastWallActive PVE matches 1 if score @s PVE_WaveKills = #TopWaveKills PVE if score @s PVE_WaveKills matches 1.. run scoreboard players add @s PVE_EmeraldGained 8
