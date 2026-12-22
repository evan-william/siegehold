function rb:classes/common/team
function rb:classes/kits/somake_evoker_fortitude_scribe
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Evoker Fortitude Scribe Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Evoker Fortitude Scribe!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
