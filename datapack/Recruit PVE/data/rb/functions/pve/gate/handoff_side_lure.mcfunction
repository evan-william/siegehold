tag @e[tag=PVESideGateHandoffNow] remove PVESideGateHandoffNow
execute at @e[type=sheep,tag=PVESideGateLure,limit=1] as @e[tag=PVESideEnemy,tag=!PVESideGateReached,distance=..6] run tag @s add PVESideGateHandoffNow
execute as @e[tag=PVESideGateHandoffNow] run tag @s add PVESideGateReached
execute if entity @e[tag=PVESideGateHandoffNow] unless score #SideGateRespawnDelay PVE_Timer matches 1.. run scoreboard players set #SideGateRespawnDelay PVE_Timer 1
execute at @e[type=sheep,tag=PVESideGateLure,limit=1] if entity @e[tag=PVESideGateHandoffNow] run kill @e[type=sheep,tag=PVESideGateLure,distance=..2]
tag @e[tag=PVESideGateHandoffNow] remove PVESideGateHandoffNow
