function rb:classes/common/team
function rb:classes/kits/inferno_battlemage
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Inferno Battlemage Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Inferno Battlemage!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Inferno Battlemage Kit Claimed!","color":"gold"}
function rb:classes/common/finish
