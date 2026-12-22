function rb:classes/common/team
function rb:classes/kits/golden_horn_reaver
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Golden Horn Reaver Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Golden Horn Reaver!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Golden Horn Reaver Kit Claimed!","color":"gold"}
function rb:classes/common/finish
