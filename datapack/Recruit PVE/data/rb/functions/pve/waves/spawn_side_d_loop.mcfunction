execute if score #SideSpawnDCount PVE matches 1.. if entity @e[tag=PVESideGate,limit=1] at @e[tag=PVESideGate,sort=nearest,limit=1] at @e[type=armor_stand,tag=PVEEnemySpawnD,sort=nearest,limit=1] run function rb:pve/waves/spawn_side_d_one
execute if score #SideSpawnDCount PVE matches 1.. unless entity @e[tag=PVESideGate,limit=1] at @e[type=armor_stand,tag=PVEEnemySpawnD,sort=random,limit=1] run function rb:pve/waves/spawn_side_d_one
scoreboard players remove #SideSpawnDCount PVE 1
