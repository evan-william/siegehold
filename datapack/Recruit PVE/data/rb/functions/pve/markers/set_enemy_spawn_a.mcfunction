kill @e[type=armor_stand,tag=PVEEnemySpawnA,tag=!PVEEnemySpawnAIndoor,distance=..4]
summon armor_stand ~ ~ ~ {Tags:["PVEEnemySpawn","PVEEnemySpawnA","PVEEnemySpawnAOutdoor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Enemy Spawn A","color":"red","bold":true}',CustomNameVisible:1b}
particle minecraft:flame ~ ~1 ~ 0.5 0.8 0.5 0.03 30 normal
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Enemy Spawn A set.","color":"red"}]
kill @s
