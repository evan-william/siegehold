scoreboard players set #Difficulty PVE 1
scoreboard players set Difficulty PVE 1
difficulty easy
title @a title {"text":"PVE DIFFICULTY: EASY","color":"green","bold":true}
title @a subtitle {"text":"Fewer reinforcements. Softer enemy pressure.","color":"gray"}
playsound minecraft:block.note_block.chime master @a ~ ~ ~ 10000 1.25
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Difficulty set to EASY.","color":"green"}]
