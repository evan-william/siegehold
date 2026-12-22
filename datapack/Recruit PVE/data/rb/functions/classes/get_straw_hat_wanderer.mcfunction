function rb:classes/common/team
function rb:classes/kits/straw_hat_wanderer
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Straw Hat Wanderer Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Straw Hat Wanderer!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Straw Hat Wanderer Kit Claimed!","color":"gold"}
function rb:classes/common/finish
