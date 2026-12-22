tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Wave starting in ","color":"gray"},{"text":"1","color":"green","bold":true},{"text":"...","color":"gray"}]
title @a times 0 18 5
title @a subtitle {"text":"Wave starting in 1...","color":"green","bold":true}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 1.8 1.25
execute as @a at @s run playsound minecraft:block.note_block.bass master @s ~ ~ ~ 1.0 0.75
execute as @a at @s run playsound minecraft:block.beacon.power_select master @s ~ ~ ~ 0.65 1.25
