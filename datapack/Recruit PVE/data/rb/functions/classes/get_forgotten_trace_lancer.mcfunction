function rb:classes/common/team
function rb:classes/kits/forgotten_trace_lancer
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Forgotten Trace Lancer Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Forgotten Trace Lancer!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Forgotten Trace Lancer Kit Claimed!","color":"gold"}
function rb:classes/common/finish
