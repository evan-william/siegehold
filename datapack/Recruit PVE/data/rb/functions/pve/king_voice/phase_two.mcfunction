scoreboard players set #KingVoicePhase PVE 2
scoreboard players set #KingVoiceCD PVE 140
tellraw @a [{"text":"[King] ","color":"gold","bold":true},{"text":"I am wounded. Send healing and hold the inner line!","color":"yellow"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.king.phase_two_01 master @s ~ ~ ~ 10000 1
playsound minecraft:item.goat_horn.sound.2 master @a ~ ~ ~ 10000 0.85
execute at @e[tag=PVEKing,limit=1] run particle minecraft:totem_of_undying ~ ~1.2 ~ 0.8 0.6 0.8 0.08 45 force @a
