function rb:classes/common/team
function rb:classes/kits/earthquake_monk
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Earthquake Monk Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Earthquake Monk!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Earthquake Monk Kit Claimed!","color":"gold"}
function rb:classes/common/finish
