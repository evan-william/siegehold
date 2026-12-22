function rb:classes/common/team
function rb:classes/kits/michelangelo_sparkspin
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Michelangelo Sparkspin Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Michelangelo Sparkspin!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Michelangelo Sparkspin Kit Claimed!","color":"gold"}
function rb:classes/common/finish
