function rb:classes/common/team
function rb:classes/kits/somake_void_corruption_neophyte
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Void Corruption Neophyte Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Void Corruption Neophyte!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
