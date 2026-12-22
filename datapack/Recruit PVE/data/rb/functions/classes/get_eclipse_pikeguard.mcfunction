function rb:classes/common/team
function rb:classes/kits/eclipse_pikeguard
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Eclipse Pikeguard Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Eclipse Pikeguard!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Eclipse Pikeguard Kit Claimed!","color":"gold"}
function rb:classes/common/finish
