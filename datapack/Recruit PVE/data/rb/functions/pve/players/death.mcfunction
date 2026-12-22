tag @s add PVEDead
scoreboard players operation @s PVE_DeathsSeen = @s PVE_Deaths
scoreboard players add @s PVE_DeathTotal 1
execute if score #Active PVE matches 1 if score #WaveRewarded PVE matches 0 run scoreboard players add #WavePlayerDeaths PVE 1
gamemode spectator @s
title @s times 5 70 25
title @s title {"text":"YOU FELL","color":"dark_red","bold":true}
title @s subtitle {"text":"A Revive Merchant can return one fallen defender.","color":"gray","italic":true}
tellraw @a [{"text":"[Fallen] ","color":"dark_red","bold":true},{"selector":"@s","color":"red","bold":true},{"text":" has fallen and entered spectator mode.","color":"gray"}]
playsound minecraft:entity.wither.hurt master @a ~ ~ ~ 0.9 0.65
playsound minecraft:block.bell.resonate master @a ~ ~ ~ 0.8 0.55
execute at @s run particle minecraft:soul ~ ~1.2 ~ 0.8 1.0 0.8 0.05 90 force @a
execute at @s run particle minecraft:large_smoke ~ ~1.4 ~ 0.9 0.7 0.9 0.03 70 force @a
execute if score #Active PVE matches 1 if entity @a[team=Defender] unless entity @a[team=Defender,gamemode=!spectator,tag=!PVEDead] run function rb:pve/lose
