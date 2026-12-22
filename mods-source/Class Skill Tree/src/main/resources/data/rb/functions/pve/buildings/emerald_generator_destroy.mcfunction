tellraw @a {"text":"[!] Emerald Generator destroyed!","color":"dark_red","bold":true}
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.85
playsound minecraft:block.amethyst_block.break master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.glass.break master @a ~ ~ ~ 10000 0.65
particle minecraft:block minecraft:emerald_block ~ ~2 ~ 1.4 1.5 1.4 0.18 90 force
particle minecraft:poof ~ ~1.4 ~ 1.0 1.0 1.0 0.1 55 force
kill @e[tag=PVEEmeraldGeneratorLabel,distance=..8]
function rb:pve/buildings/emerald_generator_cleanup
kill @s
