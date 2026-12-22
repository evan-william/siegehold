scoreboard players set #Difficulty PVE 3
scoreboard players set Difficulty PVE 3
difficulty hard
title @a title {"text":"PVE DIFFICULTY: HARD","color":"red","bold":true}
title @a subtitle {"text":"More mobs, tougher bodies, faster attacks.","color":"gold"}
playsound minecraft:event.raid.horn master @a ~ ~ ~ 10000 0.85
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Difficulty set to HARD.","color":"red"}]
