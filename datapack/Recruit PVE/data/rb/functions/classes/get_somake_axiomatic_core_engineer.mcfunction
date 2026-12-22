function rb:classes/common/team
function rb:classes/kits/somake_axiomatic_core_engineer
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Axiomatic Core Engineer Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Axiomatic Core Engineer!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
