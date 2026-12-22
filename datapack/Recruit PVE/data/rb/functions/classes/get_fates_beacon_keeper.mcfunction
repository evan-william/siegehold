function rb:classes/common/team
function rb:classes/kits/fates_beacon_keeper
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Fates Beacon Keeper Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Fates Beacon Keeper!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Fates Beacon Keeper Kit Claimed!","color":"gold"}
function rb:classes/common/finish
