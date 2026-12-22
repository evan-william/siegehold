function rb:classes/common/team
function rb:classes/kits/somake_tidebound_serpent_archon
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Tidebound Serpent Archon Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Tidebound Serpent Archon!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
