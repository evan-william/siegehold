execute at @e[type=armor_stand,tag=PVEEnemySpawn] run particle minecraft:cloud ~ ~0.2 ~ 0.45 0.2 0.45 0.03 16 normal
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVEFlankerExtraEnemy,tag=!PVEFlying,tag=!PVESpawnSpreaded] at @s run spreadplayers ~ ~ 1 3 false @s
tag @e[tag=PVEEnemy,tag=!PVESpawnSpreaded] add PVESpawnSpreaded
