function rb:classes/common/team
function rb:classes/kits/fogbound_duelist
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Fogbound Duelist Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Fogbound Duelist!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Fogbound Duelist Kit Claimed!","color":"gold"}
function rb:classes/common/finish
