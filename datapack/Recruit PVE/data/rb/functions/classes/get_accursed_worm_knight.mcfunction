function rb:classes/common/team
function rb:classes/kits/accursed_worm_knight
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Accursed Worm Knight Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Accursed Worm Knight!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Accursed Worm Knight Kit Claimed!","color":"gold"}
function rb:classes/common/finish
