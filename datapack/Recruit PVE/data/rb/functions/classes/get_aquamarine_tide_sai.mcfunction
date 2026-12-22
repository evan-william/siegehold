function rb:classes/common/team
function rb:classes/kits/aquamarine_tide_sai
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Aquamarine Tide Sai Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Aquamarine Tide Sai!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Aquamarine Tide Sai Kit Claimed!","color":"gold"}
function rb:classes/common/finish
