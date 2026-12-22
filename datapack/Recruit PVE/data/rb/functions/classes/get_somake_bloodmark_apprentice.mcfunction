function rb:classes/common/team
function rb:classes/kits/somake_bloodmark_apprentice
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Bloodmark Apprentice Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Bloodmark Apprentice!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
