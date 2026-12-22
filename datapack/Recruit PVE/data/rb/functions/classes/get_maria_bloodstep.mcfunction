function rb:classes/common/team
function rb:classes/kits/maria_bloodstep
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Maria Bloodstep Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Maria Bloodstep!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Maria Bloodstep Kit Claimed!","color":"gold"}
function rb:classes/common/finish
