function rb:classes/common/team
function rb:classes/kits/flame_annihilator
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Flame Annihilator Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Flame Annihilator!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Flame Annihilator Kit Claimed!","color":"gold"}
function rb:classes/common/finish
