function rb:classes/common/team
function rb:classes/kits/twinned_vowblade
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Twinned Vowblade Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Twinned Vowblade!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Twinned Vowblade Kit Claimed!","color":"gold"}
function rb:classes/common/finish
