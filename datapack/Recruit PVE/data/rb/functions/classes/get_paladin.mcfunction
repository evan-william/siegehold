function rb:classes/common/team
function rb:classes/kits/paladin
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Paladin Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Paladin!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Paladin Kit Claimed!","color":"gold"}
function rb:classes/common/finish
