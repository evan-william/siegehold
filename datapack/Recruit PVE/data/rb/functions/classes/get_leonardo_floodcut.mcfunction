function rb:classes/common/team
function rb:classes/kits/leonardo_floodcut
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Leonardo Floodcut Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Leonardo Floodcut!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Leonardo Floodcut Kit Claimed!","color":"gold"}
function rb:classes/common/finish
