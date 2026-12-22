function rb:classes/common/team
function rb:classes/kits/silver_river_nagamaki
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Silver River Nagamaki Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Silver River Nagamaki!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Silver River Nagamaki Kit Claimed!","color":"gold"}
function rb:classes/common/finish
