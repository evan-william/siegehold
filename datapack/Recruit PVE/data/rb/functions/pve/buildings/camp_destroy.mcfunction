tellraw @a {"text":"[!] Defense Camp destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.wood.break master @a ~ ~ ~ 10000 0.65
particle minecraft:block minecraft:oak_planks ~ ~1 ~ 1.5 1.2 1.5 0.15 70 force
kill @e[tag=PVECampLabel,distance=..8]
kill @s