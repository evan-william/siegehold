stopsound @a
gamerule maxEntityCramming 0
schedule clear rb:start_prepare_loop
schedule clear rb:start_sequence_a
schedule clear rb:start_sequence_b
schedule clear rb:start_sequence_c
schedule clear rb:start_sequence_d
function rb:pve/reset
scoreboard players set #StartPrep PVE 20
title @a times 10 55 10
title @a title {"text":"PREPARE THE WALLS","color":"gold","bold":true}
title @a subtitle {"text":"The siege begins in 20 seconds.","color":"yellow","bold":true}
execute as @a at @s run playsound war_horns:erebor record @s ~ ~ ~ 10000 0.9
execute as @a at @s run playsound minecraft:block.beacon.activate master @s ~ ~ ~ 10000 0.7
execute as @a at @s run playsound minecraft:item.goat_horn.sound.0 master @s ~ ~ ~ 10000 0.75
execute at @a run particle minecraft:end_rod ~ ~2 ~ 8 2 8 0.05 90 force @a
schedule function rb:start_prepare_loop 20t
