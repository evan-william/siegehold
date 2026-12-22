tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Wave starting in ","color":"gray"},{"text":"2","color":"gold","bold":true},{"text":"...","color":"gray"}]
title @a times 0 18 5
title @a subtitle {"text":"Wave starting in 2...","color":"gold","bold":true}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 1.7 1.0
execute as @a at @s run playsound minecraft:block.note_block.bass master @s ~ ~ ~ 0.9 0.65
