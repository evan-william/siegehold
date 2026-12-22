execute unless entity @e[tag=PVEKing] run scoreboard players set #KingHealthPrev PVE 0
execute unless entity @e[tag=PVEKing] run scoreboard players set #KingVoicePhase PVE 0
execute if entity @e[tag=PVEKing] if score #KingVoiceCD PVE matches 1.. run scoreboard players remove #KingVoiceCD PVE 1
execute if entity @e[tag=PVEKing] as @e[tag=PVEKing,limit=1] store result score #KingHealthNow PVE run data get entity @s Health
execute if entity @e[tag=PVEKing] if score #KingHealthNow PVE matches 31..70 if score #KingVoicePhase PVE matches 0 run function rb:pve/king_voice/phase_two
execute if entity @e[tag=PVEKing] if score #KingHealthNow PVE matches ..30 unless score #KingVoicePhase PVE matches 1 run function rb:pve/king_voice/phase_one
execute if entity @e[tag=PVEKing] if score #KingHealthPrev PVE matches 1.. if score #KingHealthNow PVE < #KingHealthPrev PVE if score #KingVoiceCD PVE matches ..0 run function rb:pve/king_voice/hit
execute if entity @e[tag=PVEKing] run scoreboard players operation #KingHealthPrev PVE = #KingHealthNow PVE
