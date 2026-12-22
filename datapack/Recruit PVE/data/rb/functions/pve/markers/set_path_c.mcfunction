scoreboard players add #PathC PVE_Path 1
summon armor_stand ~ ~ ~ {Tags:["PVEPath","PVEPathC","PVEPathFresh"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Enemy Path C","color":"red","bold":true}',CustomNameVisible:1b}
execute rotated as @s run tp @e[type=armor_stand,tag=PVEPathFresh,distance=..2,limit=1,sort=nearest] ~ ~ ~ ~ ~
scoreboard players operation @e[type=armor_stand,tag=PVEPathFresh,distance=..2,limit=1,sort=nearest] PVE_Path = #PathC PVE_Path
tag @e[type=armor_stand,tag=PVEPathFresh,distance=..2,limit=1,sort=nearest] remove PVEPathFresh
particle minecraft:dust 0.9 0 0.2 1 ~ ~1 ~ 0.35 0.35 0.35 0.02 20 normal
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Enemy Path C waypoint placed. Rotate markers toward the next point/gate.","color":"red"}]
kill @s
