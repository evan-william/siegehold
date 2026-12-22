scoreboard players set #Difficulty PVE 2
scoreboard players set Difficulty PVE 2
difficulty normal
title @a title {"text":"PVE DIFFICULTY: NORMAL","color":"yellow","bold":true}
title @a subtitle {"text":"Baseline siege pressure.","color":"gray"}
playsound minecraft:block.note_block.chime master @a ~ ~ ~ 10000 1
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Difficulty set to NORMAL.","color":"yellow"}]
