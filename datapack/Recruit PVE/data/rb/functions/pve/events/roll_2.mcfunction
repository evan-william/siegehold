title @a times 3 45 12
title @a title {"text":"ROLLING...","color":"gold","bold":true}
title @a subtitle {"text":"A strange pressure gathers beyond the gate.","color":"gold"}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 2.2 1.5
execute as @a at @s run playsound minecraft:block.stone_button.click_on master @s ~ ~ ~ 2.0 1.6
execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.9 1.5
schedule function rb:pve/events/roll_3 24t