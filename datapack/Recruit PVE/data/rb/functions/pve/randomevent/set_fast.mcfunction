function rb:pve/events/cancel_roll
scoreboard players set #EventInterval RB_EventInterval 12000
scoreboard players set #EventEnabled RB_EventEnabled 1
scoreboard players set #EventTimer RB_Event 0
tellraw @a [{"text":"[PVE Random Event] ","color":"dark_gray"},{"text":"FAST","color":"yellow","bold":true},{"text":" - events every 10 minutes.","color":"gray"}]
title @a title {"text":"EVENT MODE: FAST","color":"yellow","bold":true}
title @a subtitle {"text":"Random PVE events every 10 minutes","color":"gray"}
playsound minecraft:block.note_block.pling master @a ~ ~ ~ 10000 1.2
