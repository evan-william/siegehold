function rb:classes/common/team
function rb:classes/kits/old_knight_bulwark
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Old Knight Bulwark Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Old Knight Bulwark!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Old Knight Bulwark Kit Claimed!","color":"gold"}
function rb:classes/common/finish
