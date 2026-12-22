function rb:classes/common/team
function rb:classes/kits/shredder_thornlord
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Shredder Thornlord Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Shredder Thornlord!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Shredder Thornlord Kit Claimed!","color":"gold"}
function rb:classes/common/finish
