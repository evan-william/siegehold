function rb:classes/common/team
function rb:classes/kits/ranah_dancing_blade
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Ranah Dancing Blade Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Ranah Dancing Blade!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Ranah Dancing Blade Kit Claimed!","color":"gold"}
function rb:classes/common/finish
