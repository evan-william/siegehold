title @a times 3 45 12
title @a title {"text":"ROLLING...","color":"red","bold":true}
title @a subtitle {"text":"Enemy movement detected.","color":"gold"}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 2.2 1.25
execute as @a at @s run playsound minecraft:block.comparator.click master @s ~ ~ ~ 2.0 1.45
execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.9 1.25
schedule function rb:pve/events/roll_4 30t