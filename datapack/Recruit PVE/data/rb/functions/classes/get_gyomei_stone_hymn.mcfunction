function rb:classes/common/team
function rb:classes/kits/gyomei_stone_hymn
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Gyomei Stone Hymn Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Gyomei Stone Hymn!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Gyomei Stone Hymn Kit Claimed!","color":"gold"}
function rb:classes/common/finish
