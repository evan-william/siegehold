scoreboard players add #KingMaintenance PVE_Timer 1
execute if score #KingMaintenance PVE_Timer matches 20.. run team join Defender @e[tag=PVEKing]
execute if score #KingMaintenance PVE_Timer matches 20.. run effect give @e[tag=PVEKing] minecraft:resistance 2 1 true
execute if score #KingMaintenance PVE_Timer matches 20.. run effect give @e[tag=PVEKing] minecraft:slowness 2 1 true
execute if score #KingMaintenance PVE_Timer matches 20.. run scoreboard players set #KingMaintenance PVE_Timer 0
scoreboard players add #KingVoiceTick PVE_Timer 1
execute if entity @e[tag=PVEKing] if score #KingVoiceTick PVE_Timer matches 20.. run function rb:pve/king_voice_loop
execute if score #KingVoiceTick PVE_Timer matches 20.. run scoreboard players set #KingVoiceTick PVE_Timer 0
execute if score #Active PVE matches 1 unless entity @e[tag=PVEKing] run function rb:pve/lose
