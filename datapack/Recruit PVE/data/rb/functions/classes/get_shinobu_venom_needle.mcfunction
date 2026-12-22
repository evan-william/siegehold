function rb:classes/common/team
function rb:classes/kits/shinobu_venom_needle
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Shinobu Venom Needle Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Shinobu Venom Needle!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Shinobu Venom Needle Kit Claimed!","color":"gold"}
function rb:classes/common/finish
