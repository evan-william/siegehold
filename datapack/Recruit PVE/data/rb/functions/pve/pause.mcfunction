function rb:pve/admin/pause
title @a title {"text":"SIEGE PAUSED","color":"yellow","bold":true}
title @a subtitle [{"text":"Wave ","color":"gray"},{"score":{"name":"#Wave","objective":"PVE"},"color":"gold"},{"text":" saved. Use /function rb:pve/resume to continue.","color":"gray"}]
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Paused. Current wave/state is kept in scoreboard data. Use ","color":"gray"},{"text":"/function rb:pve/resume","color":"green"},{"text":" to continue without reset.","color":"gray"}]
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.7

