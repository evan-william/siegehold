function rb:classes/common/team
function rb:classes/kits/akai_moon_kensei
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Akai Moon Kensei Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Akai Moon Kensei!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Akai Moon Kensei Kit Claimed!","color":"gold"}
function rb:classes/common/finish
