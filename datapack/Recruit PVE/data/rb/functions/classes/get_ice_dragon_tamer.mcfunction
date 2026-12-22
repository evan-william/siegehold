function rb:classes/common/team
function rb:classes/kits/ice_dragon_tamer
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Ice Dragon Tamer Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Ice Dragon Tamer!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Ice Dragon Tamer Kit Claimed!","color":"gold"}
function rb:classes/common/finish
