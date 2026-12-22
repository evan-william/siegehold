tellraw @a {"text":"[!] Archer Tower destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.wood.break master @a ~ ~ ~ 10000 0.65
particle minecraft:block minecraft:oak_planks ~ ~2 ~ 1.8 2.2 1.8 0.18 90 force
kill @e[tag=PVEArcherTowerGuard,distance=..8]
kill @e[tag=PVEArcherTowerLabel,distance=..8]
function rb:pve/buildings/archer_tower_cleanup
kill @s