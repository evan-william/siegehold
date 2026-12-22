function rb:classes/common/team
function rb:classes/kits/wandering_spellblade
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Wandering Spellblade Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Wandering Spellblade!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Wandering Spellblade Kit Claimed!","color":"gold"}
function rb:classes/common/finish
