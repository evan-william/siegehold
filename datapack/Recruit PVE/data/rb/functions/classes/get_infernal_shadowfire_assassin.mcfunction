function rb:classes/common/team
function rb:classes/kits/infernal_shadowfire_assassin
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Infernal Shadowfire Assassin Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Infernal Shadowfire Assassin!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Infernal Shadowfire Assassin Kit Claimed!","color":"gold"}
function rb:classes/common/finish
