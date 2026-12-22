tellraw @a {"text":"[!] Skyhook Air Repeller destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.8
playsound minecraft:block.glass.break master @a ~ ~ ~ 10000 0.65
particle minecraft:block minecraft:cyan_stained_glass ~ ~2 ~ 1.8 1.8 1.8 0.2 80 force
kill @e[tag=PVEAirRepellerLabel,distance=..8]
kill @e[tag=PVEAirRepellerCore,distance=..8]
kill @e[tag=PVEAirRepellerCoreKeep,distance=..8]
function rb:pve/buildings/air_repeller_cleanup
kill @s
