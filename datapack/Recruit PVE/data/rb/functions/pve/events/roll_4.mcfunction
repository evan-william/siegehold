title @a times 3 45 12
title @a title {"text":"LOCKING IN","color":"dark_red","bold":true}
title @a subtitle {"text":"Hold formation. The field is choosing.","color":"gold"}
execute as @a at @s run playsound minecraft:block.note_block.bell master @s ~ ~ ~ 2.2 1.0
execute as @a at @s run playsound minecraft:block.note_block.basedrum master @s ~ ~ ~ 2.0 0.65
execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.9 1.0
schedule function rb:pve/events/roll_5 45t