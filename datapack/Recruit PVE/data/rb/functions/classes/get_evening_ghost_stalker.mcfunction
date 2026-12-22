function rb:classes/common/team
function rb:classes/kits/evening_ghost_stalker
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Evening Ghost Stalker Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Evening Ghost Stalker!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Evening Ghost Stalker Kit Claimed!","color":"gold"}
function rb:classes/common/finish
