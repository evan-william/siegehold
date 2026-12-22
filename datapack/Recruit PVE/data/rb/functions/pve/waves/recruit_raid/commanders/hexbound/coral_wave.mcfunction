execute if score #HexboundCoralWave PVE matches 1.. as @a at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/coral_drop_target
execute if score #HexboundCoralWave PVE matches 1.. run scoreboard players remove #HexboundCoralWave PVE 1
execute if score #HexboundCoralWave PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/hexbound/coral_wave 18t replace
