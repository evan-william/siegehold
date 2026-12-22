function rb:classes/common/team
function rb:classes/kits/crimson_reaper_acolyte
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Crimson Reaper Acolyte Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Crimson Reaper Acolyte!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Crimson Reaper Acolyte Kit Claimed!","color":"gold"}
function rb:classes/common/finish
