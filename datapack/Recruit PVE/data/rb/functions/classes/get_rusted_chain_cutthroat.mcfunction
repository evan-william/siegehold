function rb:classes/common/team
function rb:classes/kits/rusted_chain_cutthroat
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Rusted Chain Cutthroat Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Rusted Chain Cutthroat!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Rusted Chain Cutthroat Kit Claimed!","color":"gold"}
function rb:classes/common/finish
