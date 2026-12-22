function rb:classes/common/team
function rb:classes/kits/grave_sentinel_vigil
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Grave Sentinel Vigil Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Grave Sentinel Vigil!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Grave Sentinel Vigil Kit Claimed!","color":"gold"}
function rb:classes/common/finish
