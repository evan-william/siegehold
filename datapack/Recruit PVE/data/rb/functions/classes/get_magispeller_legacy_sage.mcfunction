function rb:classes/common/team
function rb:classes/kits/magispeller_legacy_sage
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Magispeller Legacy Sage Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Magispeller Legacy Sage!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
title @s subtitle {"text":"Magispeller Legacy Sage Kit Claimed!","color":"gold"}
function rb:classes/common/finish
