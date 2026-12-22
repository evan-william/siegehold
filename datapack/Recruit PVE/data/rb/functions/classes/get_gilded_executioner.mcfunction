function rb:classes/common/team
function rb:classes/kits/gilded_executioner
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Gilded Executioner Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Gilded Executioner!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Gilded Executioner Kit Claimed!","color":"gold"}
function rb:classes/common/finish
