function rb:classes/common/team
function rb:classes/kits/holy_lancer
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Holy Lancer Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Holy Lancer!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Holy Lancer Kit Claimed!","color":"gold"}
function rb:classes/common/finish
