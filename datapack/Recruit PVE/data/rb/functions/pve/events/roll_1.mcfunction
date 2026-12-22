title @a times 3 45 12
title @a title {"text":"ROLLING...","color":"yellow","bold":true}
title @a subtitle {"text":"The siege table begins to turn.","color":"gold"}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 2.2 1.75
execute as @a at @s run playsound minecraft:block.dispenser.dispense master @s ~ ~ ~ 2.0 1.45
execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.9 1.75
schedule function rb:pve/events/roll_2 20t