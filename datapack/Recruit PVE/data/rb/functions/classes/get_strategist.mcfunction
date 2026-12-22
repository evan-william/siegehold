function rb:classes/common/team
function rb:classes/kits/strategist
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Strategist Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Strategist!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Strategist Kit Claimed!","color":"gold"}
function rb:classes/common/finish
