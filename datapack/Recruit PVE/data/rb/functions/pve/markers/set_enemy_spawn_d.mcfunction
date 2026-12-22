kill @e[type=armor_stand,tag=PVEEnemySpawnD,tag=!PVEEnemySpawnDIndoor]
summon armor_stand ~ ~ ~ {Tags:["PVEEnemySpawnD","PVEEnemySpawnDOutdoor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Enemy Spawn D","color":"dark_red","bold":true}',CustomNameVisible:1b}
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Enemy Spawn D placed. This enables the optional Side Gate lane.","color":"red"}]
playsound minecraft:block.stone.place master @a[distance=..35] ~ ~ ~ 1.5 0.8
kill @s
