function rb:classes/common/team
function rb:classes/kits/checkmate_polemarshal
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Checkmate Polemarshal Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Checkmate Polemarshal!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Checkmate Polemarshal Kit Claimed!","color":"gold"}
function rb:classes/common/finish
