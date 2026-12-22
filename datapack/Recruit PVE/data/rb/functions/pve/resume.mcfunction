function rb:pve/admin/resume
title @a title {"text":"SIEGE RESUMED","color":"green","bold":true}
title @a subtitle [{"text":"Continuing from Wave ","color":"gray"},{"score":{"name":"#Wave","objective":"PVE"},"color":"gold"},{"text":" without reset.","color":"gray"}]
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Resumed from Wave ","color":"gray"},{"score":{"name":"#Wave","objective":"PVE"},"color":"gold","bold":true},{"text":".","color":"gray"}]
playsound minecraft:event.raid.horn master @a ~ ~ ~ 10000 0.9
