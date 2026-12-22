title @a times 0 18 5
title @a title [{"text":"PREPARATION ","color":"gold","bold":true},{"score":{"name":"#StartPrep","objective":"PVE"},"color":"yellow","bold":true}]
title @a subtitle {"text":"Check kits, buy fast, hold formation.","color":"gray"}
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 1.8 1.25
execute as @a at @s run playsound minecraft:block.note_block.bass master @s ~ ~ ~ 0.65 0.55
execute at @a run particle minecraft:ash ~ ~1.7 ~ 7 1.5 7 0.03 35 force @a
execute at @a run particle minecraft:campfire_cosy_smoke ~ ~1.8 ~ 8 2 8 0.03 30 force @a
execute if score #StartPrep PVE matches 20 run tellraw @a [{"text":"[Preparation] ","color":"gold","bold":true},{"text":"20 seconds. Final purchases, repairs, and formation checks.","color":"yellow"}]
execute if score #StartPrep PVE matches 15 run title @a subtitle {"text":"15 seconds. The horns are moving closer.","color":"gold"}
execute if score #StartPrep PVE matches 15 as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.55
execute if score #StartPrep PVE matches 10 run title @a subtitle {"text":"10 seconds. Defenders, brace the line.","color":"red","bold":true}
execute if score #StartPrep PVE matches 10 run effect give @a minecraft:resistance 6 0 true
execute if score #StartPrep PVE matches 10 as @a at @s run playsound minecraft:block.beacon.power_select master @s ~ ~ ~ 10000 0.65
execute if score #StartPrep PVE matches 5 run title @a subtitle {"text":"5 seconds. The gate is listening.","color":"dark_red","bold":true}
execute if score #StartPrep PVE matches 5 run effect give @a minecraft:darkness 2 0 true
execute if score #StartPrep PVE matches 5 as @a at @s run playsound minecraft:entity.warden.heartbeat master @s ~ ~ ~ 10000 0.9
execute if score #StartPrep PVE matches 4 run title @a subtitle {"text":"Final breath.","color":"dark_gray","italic":true}
scoreboard players remove #StartPrep PVE 1
execute if score #StartPrep PVE matches 4.. run schedule function rb:start_prepare_loop 20t
execute if score #StartPrep PVE matches ..3 run schedule function rb:start_sequence_a 20t
