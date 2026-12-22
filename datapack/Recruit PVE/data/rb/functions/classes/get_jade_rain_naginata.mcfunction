function rb:classes/common/team
function rb:classes/kits/jade_rain_naginata
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Jade Rain Naginata Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Jade Rain Naginata!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Jade Rain Naginata Kit Claimed!","color":"gold"}
function rb:classes/common/finish
