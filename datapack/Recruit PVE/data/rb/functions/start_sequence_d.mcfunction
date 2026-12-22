title @a times 5 80 25
effect clear @a minecraft:blindness
effect clear @a minecraft:darkness
effect give @a[team=Defender] minecraft:resistance 12 1 true
effect give @a[team=Defender] minecraft:regeneration 8 0 true
effect give @a[team=Defender] minecraft:haste 15 0 true
effect give @a[team=Defender] minecraft:speed 10 0 true
title @a title {"text":"THE SIEGE BEGINS","color":"red","bold":true}
title @a subtitle {"text":"Defend the King. Hold until the last wave falls.","color":"gold","bold":true}
execute as @a at @s run playsound war_horns:hornofhope record @s ~ ~ ~ 10000 1
execute as @a at @s run playsound war_horns:horn_sounds master @s ~ ~ ~ 10000 0.8
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.85
execute as @a at @s run playsound minecraft:block.beacon.power_select master @s ~ ~ ~ 10000 0.75
execute as @a at @s run playsound minecraft:entity.wither.spawn master @s ~ ~ ~ 10000 0.35
execute at @a run particle minecraft:flame ~ ~2 ~ 14 3 14 0.02 180 force @a
execute at @a run particle minecraft:campfire_cosy_smoke ~ ~2 ~ 16 3 16 0.04 120 force @a
execute at @a run particle minecraft:end_rod ~ ~2 ~ 10 2 10 0.05 120 force @a
execute at @a run particle minecraft:electric_spark ~ ~1.6 ~ 8 2 8 0.1 80 force @a
execute as @a[team=Defender,tag=!PVEManualClassGiven] run tellraw @a [{"text":"[Class Required] ","color":"red","bold":true},{"selector":"@s","color":"aqua"},{"text":" please press ","color":"yellow"},{"text":"L","color":"gold","bold":true},{"text":" and choose your class path!","color":"yellow"}]
execute as @a[team=Defender,tag=!PVEManualClassGiven] run title @s title {"text":"Choose Your Class","color":"gold","bold":true}
execute as @a[team=Defender,tag=!PVEManualClassGiven] run title @s subtitle {"text":"Press L and choose your class path.","color":"yellow"}
execute as @a[team=Defender,tag=!PVEManualClassGiven] at @s run playsound minecraft:block.note_block.bell master @s ~ ~ ~ 0.9 0.75
function rb:pve/events/cancel_roll
scoreboard players set #EventTimer RB_Event 0
scoreboard players set #Active PVE 1
scoreboard players set #NextWave PVE 100
function rb:pve/waves/start_next
