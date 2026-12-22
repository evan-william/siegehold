function rb:classes/common/team
function rb:classes/kits/tengen_flash_pair
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Tengen Flash Pair Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Tengen Flash Pair!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Tengen Flash Pair Kit Claimed!","color":"gold"}
function rb:classes/common/finish
