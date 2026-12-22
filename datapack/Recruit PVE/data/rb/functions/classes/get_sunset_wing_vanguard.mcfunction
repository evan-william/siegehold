function rb:classes/common/team
function rb:classes/kits/sunset_wing_vanguard
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Sunset Wing Vanguard Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Sunset Wing Vanguard!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Sunset Wing Vanguard Kit Claimed!","color":"gold"}
function rb:classes/common/finish
