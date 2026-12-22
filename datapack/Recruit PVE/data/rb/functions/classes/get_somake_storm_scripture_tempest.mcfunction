function rb:classes/common/team
function rb:classes/kits/somake_storm_scripture_tempest
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Storm Scripture Tempest Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Storm Scripture Tempest!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
