function rb:classes/common/team
function rb:classes/kits/dark_lord_oathbreaker
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Dark Lord Oathbreaker Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Dark Lord Oathbreaker!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Dark Lord Oathbreaker Kit Claimed!","color":"gold"}
function rb:classes/common/finish
