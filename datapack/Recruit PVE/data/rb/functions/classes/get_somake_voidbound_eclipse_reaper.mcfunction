function rb:classes/common/team
function rb:classes/kits/somake_voidbound_eclipse_reaper
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Voidbound Eclipse Reaper Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Voidbound Eclipse Reaper!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
