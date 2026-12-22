function rb:classes/common/team
function rb:classes/kits/frost_troll_breaker
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Frost Troll Breaker Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Frost Troll Breaker!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Frost Troll Breaker Kit Claimed!","color":"gold"}
function rb:classes/common/finish
