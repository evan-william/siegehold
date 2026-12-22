function rb:classes/common/team
function rb:classes/kits/somake_fang_invoker_novice
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Fang Invoker Novice Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Fang Invoker Novice!","color":"yellow"}]
execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15
function rb:classes/common/finish
