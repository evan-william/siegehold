tag @e[tag=PVEMainGateHandoffNow] remove PVEMainGateHandoffNow
tag @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVEFlankerExtraEnemy,tag=!PVEMainGateRelayed,distance=..12] add PVEMainGateHandoffNow
tag @e[tag=PVEMainGateHandoffNow] add PVEMainGateReached
tag @e[tag=PVEMainGateHandoffNow] add PVEMainGateRelayed
execute if entity @e[tag=PVEMainGateHandoffNow,limit=1] run kill @e[type=sheep,tag=PVEGateLure,distance=..2]
execute if entity @e[tag=PVEMainGateHandoffNow,limit=1] run scoreboard players set #GateRespawnDelay PVE_Timer 1
execute as @e[tag=PVEMainGateHandoffNow] at @s if entity @e[tag=PVEKing,limit=1] run siegegatehandoff @e[tag=PVEKing,sort=nearest,limit=1]
execute as @e[tag=PVEMainGateHandoffNow] at @s if entity @e[tag=PVEKing,limit=1] run function rb:pve/lure/king
tag @e[tag=PVEMainGateHandoffNow] remove PVEMainGateHandoffNow
