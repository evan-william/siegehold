function rb:pve/events/cancel_roll
scoreboard players set #EventInterval RB_EventInterval 3600
scoreboard players set #EventEnabled RB_EventEnabled 1
scoreboard players set #EventTimer RB_Event 0
tellraw @a [{"text":"[PVE Random Event] ","color":"dark_gray"},{"text":"MADNESS","color":"dark_red","bold":true},{"text":" - events every 3 minutes.","color":"gray"}]
title @a title {"text":"EVENT MODE: MADNESS","color":"dark_red","bold":true}
title @a subtitle {"text":"Random PVE events every 3 minutes","color":"gray"}
playsound war_horns:mordor master @a ~ ~ ~ 10000 0.8
