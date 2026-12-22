scoreboard players add #LureTimer PVE_Timer 1
execute if score #LureTimer PVE_Timer matches 120.. run tag @e[tag=PVEEnemy] remove PVELured
execute if score #LureTimer PVE_Timer matches 120.. run scoreboard players set #LureTimer PVE_Timer 0

execute as @e[tag=PVESideEnemy,tag=!PVESideGateReached] at @s if entity @e[tag=PVESideGateLure,distance=..5] run tag @s add PVESideGateReached
execute if score #SideGateBreached PVE matches 1.. at @e[type=armor_stand,tag=PVEEnemySpawnDIndoor] as @e[tag=PVESideEnemy,tag=!PVESideGateReached,distance=..18] run tag @s add PVESideGateReached

execute as @e[tag=PVEEnemy,tag=!PVELured,type=#rb:pve_special_lure] at @s run function rb:pve/lure/special_pull

execute as @e[tag=PVESideEnemy,tag=!PVESideGateReached,tag=!PVELured] at @s if entity @e[tag=PVESideGateLure] unless entity @e[tag=PVESideGateLure,distance=..5] run function rb:pve/lure/side_gate
execute as @e[tag=PVEFlankerExtraEnemy,tag=!PVELured] at @s if entity @e[tag=PVEKing] run function rb:pve/lure/king
execute as @e[tag=PVESideEnemy,tag=PVESideGateReached,tag=!PVELured] at @s unless entity @e[tag=PVESideGate] if entity @e[tag=PVEKing] run function rb:pve/lure/king
execute as @e[tag=PVESideEnemy,tag=PVESideGateReached,tag=!PVELured] at @s unless entity @e[tag=PVESideGateLure] if entity @e[tag=PVEKing] run function rb:pve/lure/king
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateRelayed,tag=!PVELured] at @s if score #GateBreached PVE matches 1.. if entity @e[tag=PVEKing,limit=1] run function rb:pve/lure/king
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVELured] at @s if entity @a[team=Defender,gamemode=!spectator,distance=..10] run function rb:pve/lure/player
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVELured] at @s unless entity @a[team=Defender,gamemode=!spectator,distance=..10] if entity @e[tag=PVEDefender,type=!player,type=!armor_stand,type=!pig,type=!sheep,type=!sniffer,distance=..10] run function rb:pve/lure/defender
execute if score #GateBreached PVE matches 1.. as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVEFlankerExtraEnemy,tag=!PVEMainGateRelayed,tag=!PVELured] at @s if entity @e[tag=PVEGateLure,limit=1] unless entity @e[tag=PVEGateLure,distance=..12,limit=1] run function rb:pve/lure/gate
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVELured] at @s unless score #GateBreached PVE matches 1.. unless entity @a[team=Defender,gamemode=!spectator,distance=..10] unless entity @e[tag=PVEDefender,type=!player,type=!armor_stand,type=!pig,type=!sheep,type=!sniffer,distance=..10] if entity @e[tag=PVEGateLure,limit=1] unless entity @e[tag=PVEGateLure,distance=..12,limit=1] run function rb:pve/lure/gate
tag @e[tag=PVESpecialDirectLure] remove PVELured
