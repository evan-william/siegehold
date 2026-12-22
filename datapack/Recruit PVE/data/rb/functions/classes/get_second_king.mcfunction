function rb:classes/common/team
function rb:classes/kits/second_king
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Second King Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Second King!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Second King Kit Claimed!","color":"gold"}
function rb:classes/common/finish
