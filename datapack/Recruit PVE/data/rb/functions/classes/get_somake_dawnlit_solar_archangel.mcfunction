function rb:classes/common/team
function rb:classes/kits/somake_dawnlit_solar_archangel
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Dawnlit Solar Archangel Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Dawnlit Solar Archangel!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
