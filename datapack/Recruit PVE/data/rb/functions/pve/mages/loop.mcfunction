# Spell Compatibility Recruit owns casting; this file only normalizes legacy tags.
scoreboard players add #MageTagMaintenance PVE_Timer 1
execute if score #MageTagMaintenance PVE_Timer matches 20.. run function rb:pve/mages/maintenance
execute if score #MageTagMaintenance PVE_Timer matches 20.. run scoreboard players set #MageTagMaintenance PVE_Timer 0
