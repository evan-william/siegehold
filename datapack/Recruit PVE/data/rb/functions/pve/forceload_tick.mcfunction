scoreboard players add #AnchorForceLoad PVE_Timer 1
execute if score #AnchorForceLoad PVE_Timer matches 20.. run function rb:pve/forceload_anchors
execute if score #AnchorForceLoad PVE_Timer matches 20.. run scoreboard players set #AnchorForceLoad PVE_Timer 0
