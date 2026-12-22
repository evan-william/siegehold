tellraw @a {"text":"[!] Xbow destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:item.crossbow.loading_end master @a ~ ~ ~ 10000 0.45
playsound minecraft:block.wood.break master @a ~ ~ ~ 10000 0.65
particle minecraft:block minecraft:dark_oak_planks ~ ~2 ~ 2.2 1.8 2.2 0.18 100 force
kill @e[tag=PVEXbowVisual,distance=..10]
kill @e[tag=PVEXbowBolt,distance=..70]
kill @e[tag=PVEXbowLabel,distance=..10]
function rb:pve/buildings/xbow_cleanup
kill @s
