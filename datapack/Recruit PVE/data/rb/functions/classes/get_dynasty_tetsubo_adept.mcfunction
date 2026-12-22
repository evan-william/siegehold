function rb:classes/common/team
function rb:classes/kits/dynasty_tetsubo_adept
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Dynasty Tetsubo Adept Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Dynasty Tetsubo Adept!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Dynasty Tetsubo Adept Kit Claimed!","color":"gold"}
function rb:classes/common/finish
