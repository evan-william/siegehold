function rb:classes/common/team
function rb:classes/kits/donatello_arc_staff
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Donatello Arc Staff Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Donatello Arc Staff!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Donatello Arc Staff Kit Claimed!","color":"gold"}
function rb:classes/common/finish
