function rb:classes/common/team
function rb:classes/kits/gale_worshipper
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Gale Worshipper Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Gale Worshipper!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Gale Worshipper Kit Claimed!","color":"gold"}
function rb:classes/common/finish
