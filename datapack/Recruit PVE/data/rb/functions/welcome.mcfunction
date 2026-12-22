title @s times 10 70 20
title @s title {"text":"SIEGE PVE","color":"gold","bold":true}
title @s subtitle [{"text":"Hold the gate, ","color":"yellow"},{"selector":"@s","color":"aqua","bold":true},{"text":" - the siege is alive.","color":"yellow"}]
tellraw @s [{"text":"==============================","color":"dark_gray"}]
tellraw @s [{"text":" Welcome to ","color":"gray"},{"text":"Siege PVE","color":"gold","bold":true},{"text":"!","color":"gray"}]
tellraw @s [{"text":" All systems and datapack logic are made by ","color":"gray"},{"text":"Evan William","color":"aqua","bold":true},{"text":" (","color":"gray"},{"text":"Rabpitz","color":"green","bold":true},{"text":").","color":"gray"}]
tellraw @s [{"text":" Join ","color":"gray"},{"text":"Defender","color":"blue","bold":true},{"text":" and survive 100 compressed siege waves.","color":"gray"}]
tellraw @s [{"text":" Setup tools: ","color":"yellow"},{"text":"/function rb:pve/tools/get_all_tools","color":"green"}]
tellraw @s [{"text":" Guide: ","color":"yellow"},{"text":"/function rb:start_game_guide","color":"green"}]
tellraw @s [{"text":"==============================","color":"dark_gray"}]
execute as @s at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 10000 1.2
execute as @s at @s run playsound minecraft:block.beacon.activate master @s ~ ~ ~ 10000 1.6
execute as @s at @s run playsound war_horns:hornofhope record @s ~ ~ ~ 10000 1.08
execute as @s at @s run playsound war_horns:erebor record @s ~ ~ ~ 10000 1.25
execute as @s run learnSpell learn_all
scoreboard players operation @s RB_SeenLeave = @s RB_Left
