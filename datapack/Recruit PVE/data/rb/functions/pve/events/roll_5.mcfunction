title @a times 3 45 12
title @a title {"text":"THE FIELD SHIFTS","color":"gold","bold":true}
title @a subtitle {"text":"A random siege event has arrived.","color":"gold"}
execute as @a at @s run playsound minecraft:block.end_portal_frame.fill master @s ~ ~ ~ 2.2 0.75
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 2.0 0.85
execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.9 0.75
schedule function rb:pve/events/pick 30t