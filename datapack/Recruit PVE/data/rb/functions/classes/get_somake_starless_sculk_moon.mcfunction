function rb:classes/common/team
function rb:classes/kits/somake_starless_sculk_moon
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Sculk God of War Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Sculk God of War!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
