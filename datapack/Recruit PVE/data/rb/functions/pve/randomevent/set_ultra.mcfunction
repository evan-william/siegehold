function rb:pve/events/cancel_roll
scoreboard players set #EventInterval RB_EventInterval 6000
scoreboard players set #EventEnabled RB_EventEnabled 1
scoreboard players set #EventTimer RB_Event 0
tellraw @a [{"text":"[PVE Random Event] ","color":"dark_gray"},{"text":"ULTRA","color":"gold","bold":true},{"text":" - events every 5 minutes.","color":"gray"}]
title @a title {"text":"EVENT MODE: ULTRA","color":"gold","bold":true}
title @a subtitle {"text":"Random PVE events every 5 minutes","color":"gray"}
playsound minecraft:block.note_block.pling master @a ~ ~ ~ 10000 1.0
