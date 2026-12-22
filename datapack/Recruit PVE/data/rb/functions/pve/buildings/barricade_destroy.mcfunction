tellraw @a {"text":"[!] Barricade destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.8
playsound minecraft:block.wood.break master @a ~ ~ ~ 10000 0.7
particle minecraft:block minecraft:oak_planks ~ ~1 ~ 1.1 0.8 1.1 0.15 45 force
setblock ~ ~ ~ minecraft:air destroy
kill @s