tellraw @a {"text":"[!] Field Item Collector destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.glass.break master @a ~ ~ ~ 10000 0.65
playsound minecraft:block.chest.locked master @a ~ ~ ~ 10000 0.7
particle minecraft:block minecraft:green_stained_glass ~ ~2 ~ 1.6 1.4 1.6 0.18 70 force
kill @e[tag=PVEItemCollectorLabel,distance=..8]
kill @e[tag=PVEItemCollectorTube,distance=..8]
function rb:pve/buildings/item_collector_cleanup
kill @s
