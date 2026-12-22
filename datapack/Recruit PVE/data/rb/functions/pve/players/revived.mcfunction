tag @s remove PVEDead
tag @s remove PVEReviveTarget
team join Defender @s
gamemode survival @s
scoreboard players operation @s PVE_DeathsSeen = @s PVE_Deaths
effect give @s minecraft:regeneration 12 2 true
effect give @s minecraft:resistance 10 1 true
effect give @s minecraft:absorption 15 1 true
effect give @s minecraft:fire_resistance 12 0 true
title @s times 5 70 25
title @s title {"text":"REVIVED","color":"green","bold":true}
title @s subtitle {"text":"Back to the line.","color":"gold"}
tellraw @a [{"text":"[Revive] ","color":"green","bold":true},{"selector":"@s","color":"aqua","bold":true},{"text":" has been pulled back from death.","color":"gray"}]
playsound minecraft:item.totem.use master @a ~ ~ ~ 1.2 1.0
execute at @s run particle minecraft:totem_of_undying ~ ~1.2 ~ 1.0 1.1 1.0 0.12 140 force @a
