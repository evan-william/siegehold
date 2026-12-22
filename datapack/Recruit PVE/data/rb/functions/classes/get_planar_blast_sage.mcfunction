function rb:classes/common/team
function rb:classes/kits/planar_blast_sage
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Planar Blast Sage Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Planar Blast Sage!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Planar Blast Sage Kit Claimed!","color":"gold"}
function rb:classes/common/finish
