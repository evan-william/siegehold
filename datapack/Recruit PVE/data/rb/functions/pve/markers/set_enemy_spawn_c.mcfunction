kill @e[type=armor_stand,tag=PVEEnemySpawnC,tag=!PVEEnemySpawnCIndoor,distance=..4]
summon armor_stand ~ ~ ~ {Tags:["PVEEnemySpawn","PVEEnemySpawnC","PVEEnemySpawnCOutdoor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Enemy Spawn C","color":"red","bold":true}',CustomNameVisible:1b}
particle minecraft:flame ~ ~1 ~ 0.5 0.8 0.5 0.03 30 normal
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Enemy Spawn C set.","color":"red"}]
kill @s
