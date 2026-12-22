function rb:classes/common/team
function rb:classes/kits/netherite_oni_breaker
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Netherite Oni Breaker Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Netherite Oni Breaker!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Netherite Oni Breaker Kit Claimed!","color":"gold"}
function rb:classes/common/finish
