scoreboard players set #KingVoicePhase PVE 1
scoreboard players set #KingVoiceCD PVE 180
tellraw @a [{"text":"[King] ","color":"gold","bold":true},{"text":"My crown is cracking. If I fall, make the gate my grave and their warning.","color":"red","bold":true}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.king.phase_one_01 master @s ~ ~ ~ 10000 1
playsound minecraft:item.goat_horn.sound.0 master @a ~ ~ ~ 10000 0.65
execute at @e[tag=PVEKing,limit=1] run particle minecraft:damage_indicator ~ ~1.4 ~ 1.0 0.8 1.0 0.08 35 force @a
