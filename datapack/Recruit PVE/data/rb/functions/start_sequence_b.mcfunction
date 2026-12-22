title @a times 0 28 8
effect give @a minecraft:blindness 4 1 true
effect give @a minecraft:darkness 4 0 true
effect give @a minecraft:resistance 8 0 true
title @a title {"text":"2","color":"gold","bold":true}
title @a subtitle {"text":"Horn calls roll across the walls.","color":"yellow"}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 10000 0.85
execute as @a at @s run playsound minecraft:block.beacon.activate master @s ~ ~ ~ 10000 0.65
execute at @a run particle minecraft:campfire_cosy_smoke ~ ~1.6 ~ 12 2 12 0.04 110 force @a
time set noon
weather clear
schedule function rb:start_sequence_c 40t
