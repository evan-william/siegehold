kill @e[type=armor_stand,tag=PVEEnemySpawnB,tag=!PVEEnemySpawnBIndoor,distance=..4]
summon armor_stand ~ ~ ~ {Tags:["PVEEnemySpawn","PVEEnemySpawnB","PVEEnemySpawnBOutdoor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Enemy Spawn B","color":"red","bold":true}',CustomNameVisible:1b}
particle minecraft:flame ~ ~1 ~ 0.5 0.8 0.5 0.03 30 normal
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Enemy Spawn B set.","color":"red"}]
kill @s
