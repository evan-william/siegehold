function rb:classes/common/team
function rb:classes/kits/redeemer_absolver
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Redeemer Absolver Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Redeemer Absolver!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Redeemer Absolver Kit Claimed!","color":"gold"}
function rb:classes/common/finish
