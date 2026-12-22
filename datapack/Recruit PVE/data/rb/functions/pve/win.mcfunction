function rb:pve/music/stop
function rb:pve/events/cancel_roll
scoreboard players set #Active PVE 0
tag @a remove PVEStartClassGiven
tag @a remove PVEAutoRandomClass
function rb:pve/report/show
title @a times 20 180 80
title @a title {"text":"SIEGE CLEARED","color":"gold","bold":true}
title @a subtitle {"text":"The castle stands. The final horn answers the dawn.","color":"yellow","bold":true}
effect give @a[team=Defender] minecraft:hero_of_the_village 60 2 true
effect give @a[team=Defender] minecraft:regeneration 15 2 true
effect give @a[team=Defender] minecraft:resistance 20 1 true
effect give @a[team=Defender] minecraft:glowing 15 0 true
playsound minecraft:ui.toast.challenge_complete master @a ~ ~ ~ 10000 0.8
playsound war_horns:hornofhope record @a ~ ~ ~ 10000 1.0
playsound war_horns:erebor record @a ~ ~ ~ 10000 0.9
playsound minecraft:entity.ender_dragon.death master @a ~ ~ ~ 10000 1.45
playsound minecraft:entity.firework_rocket.twinkle master @a ~ ~ ~ 10000 1.1
execute at @a run particle minecraft:firework ~ ~2 ~ 18 5 18 0.08 220 force @a
execute at @a run particle minecraft:totem_of_undying ~ ~1.3 ~ 2 2 2 0.12 120 force @a
execute at @a run particle minecraft:end_rod ~ ~2.4 ~ 12 3 12 0.05 160 force @a
execute at @a run particle minecraft:firework ~ ~2.4 ~ 24 6 24 0.1 320 force @a
execute at @a run particle minecraft:totem_of_undying ~ ~1.5 ~ 4 3 4 0.18 180 force @a
give @a[team=Defender] minecraft:emerald_block 8
give @a[team=Defender] minecraft:totem_of_undying 1
tellraw @a [{"text":"[Victory] ","color":"gold","bold":true},{"text":"Wave 100 cleared. The castle survives the siege.","color":"yellow","bold":true}]
schedule function rb:pve/ending/win_1 60t

