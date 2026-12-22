tellraw @a {"text":"[!] Siege Observatory destroyed; tactical scans are offline.","color":"dark_red","bold":true}
playsound minecraft:block.glass.break master @a ~ ~ ~ 2 0.7
particle block minecraft:deepslate_bricks ~ ~3 ~ 1.8 2.0 1.8 0.15 90 force
function rb:pve/buildings/siege_observatory_cleanup
kill @s
