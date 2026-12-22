function rb:classes/common/team
function rb:classes/kits/phantasm_rogue
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Phantasm Rogue Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Phantasm Rogue!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Phantasm Rogue Kit Claimed!","color":"gold"}
function rb:classes/common/finish
