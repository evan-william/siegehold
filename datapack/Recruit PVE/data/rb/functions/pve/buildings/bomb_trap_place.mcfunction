execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 15
setblock ~ ~ ~ minecraft:stone_pressure_plate replace
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:["PVEBombTrap","PVEDefender"]}
summon armor_stand ~ ~1.15 ~ {Marker:1b,Invisible:1b,NoGravity:1b,CustomName:'{"text":"Bomb Trap","color":"red","bold":true}',CustomNameVisible:1b,Tags:["PVEBombTrapLabel"]}
particle minecraft:smoke ~ ~0.2 ~ 0.4 0.1 0.4 0.02 24 force
playsound minecraft:block.stone_pressure_plate.click_on master @a[distance=..60] ~ ~ ~ 1.2 0.8
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Bomb Trap armed.","color":"red"}]
kill @s
