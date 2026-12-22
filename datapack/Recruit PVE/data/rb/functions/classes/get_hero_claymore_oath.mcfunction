function rb:classes/common/team
function rb:classes/kits/hero_claymore_oath
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Hero Claymore Oath Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Hero Claymore Oath!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Hero Claymore Oath Kit Claimed!","color":"gold"}
function rb:classes/common/finish
