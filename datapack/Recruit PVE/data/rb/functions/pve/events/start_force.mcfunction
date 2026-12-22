function rb:pve/events/cancel_roll
scoreboard players set #EventRolling RB_Event 1
scoreboard players set #EventPick RB_Event 0
title @a times 5 70 20
title @a title {"text":"FATE IS CHOOSING","color":"gold","bold":true}
title @a subtitle {"text":"A new siege event is being drawn...","color":"yellow"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"Fate is choosing the next siege event...","color":"gold","bold":true}]
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 2.0 1.8
execute as @a at @s run playsound war_horns:viking1 master @s ~ ~ ~ 2.0 1.1
execute as @a at @s run playsound minecraft:block.beacon.activate master @s ~ ~ ~ 1.2 0.8
schedule function rb:pve/events/roll_1 25t
