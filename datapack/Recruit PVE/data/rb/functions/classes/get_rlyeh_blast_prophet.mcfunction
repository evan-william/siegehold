function rb:classes/common/team
function rb:classes/kits/rlyeh_blast_prophet
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Rlyeh Blast Prophet Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Rlyeh Blast Prophet!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Rlyeh Blast Prophet Kit Claimed!","color":"gold"}
function rb:classes/common/finish
