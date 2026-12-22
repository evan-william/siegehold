tellraw @a {"text":"[!] Mortar destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.stone.break master @a ~ ~ ~ 10000 0.7
playsound minecraft:block.anvil.land master @a ~ ~ ~ 10000 0.55
particle minecraft:block minecraft:stone_bricks ~ ~2 ~ 1.8 1.8 1.8 0.2 80 force
kill @e[tag=PVEMortarVisual,distance=..8]
kill @e[tag=PVEMortarLabel,distance=..8]
function rb:pve/buildings/mortar_cleanup
kill @s