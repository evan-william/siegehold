function rb:classes/common/team
function rb:classes/kits/igneel_flame_lord
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Igneel Flame Lord Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Igneel Flame Lord!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Igneel Flame Lord Kit Claimed!","color":"gold"}
function rb:classes/common/finish
