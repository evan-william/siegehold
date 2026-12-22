function rb:pve/music/stop
function rb:pve/events/cancel_roll
scoreboard players set #Active PVE 0
tag @a remove PVEStartClassGiven
tag @a remove PVEAutoRandomClass
function rb:pve/report/show
title @a times 10 120 50
title @a title {"text":"THE SIEGE IS LOST","color":"dark_red","bold":true}
title @a subtitle {"text":"The king or the last defender has fallen.","color":"red"}
effect give @a[team=Defender] minecraft:blindness 8 0 true
effect give @a[team=Defender] minecraft:slowness 8 2 true
effect give @a[team=Defender] minecraft:darkness 10 0 true
effect give @a[team=Defender] minecraft:weakness 10 1 true
execute as @a at @s run playsound minecraft:entity.wither.death master @s ~ ~ ~ 10000 0.65
execute as @a at @s run playsound war_horns:dwellers master @s ~ ~ ~ 10000 0.62
execute as @a at @s run playsound war_horns:viking1 record @s ~ ~ ~ 10000 0.55
execute as @a at @s run playsound minecraft:block.bell.resonate master @s ~ ~ ~ 10000 0.48
execute at @a run particle minecraft:large_smoke ~ ~2 ~ 24 5 24 0.04 260 force @a
execute at @a run particle minecraft:ash ~ ~1.4 ~ 20 4 20 0.04 220 force @a
execute at @a run particle minecraft:soul ~ ~1.5 ~ 6 3 6 0.04 120 force @a
schedule function rb:pve/ending/lose_1 20t
schedule function rb:pve/ending/lose_music 60t

