kill @e[type=armor_stand,tag=PVEEnemySpawnCIndoor]
summon armor_stand ~ ~ ~ {Tags:["PVEEnemySpawnIndoor","PVEEnemySpawnCIndoor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Enemy Spawn C Indoor","color":"dark_red","bold":true}',CustomNameVisible:1b}
particle minecraft:soul_fire_flame ~ ~1 ~ 0.5 0.8 0.5 0.03 30 normal
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Enemy Spawn C Indoor set. It activates after the main gate is breached.","color":"red"}]
kill @s
