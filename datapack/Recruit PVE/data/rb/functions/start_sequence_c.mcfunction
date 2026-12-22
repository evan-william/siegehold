title @a times 0 28 8
effect give @a minecraft:blindness 3 1 true
effect give @a minecraft:darkness 3 0 true
effect give @a minecraft:absorption 10 1 true
title @a title {"text":"1","color":"red","bold":true}
title @a subtitle {"text":"Shields up. No one breaks the line.","color":"gold","bold":true}
gamemode survival @a[team=Defender]
effect give @a[team=Defender] minecraft:resistance 5 1 true
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 10000 0.95
execute as @a at @s run playsound minecraft:item.shield.block master @s ~ ~ ~ 10000 0.8
execute at @a run particle minecraft:crit ~ ~1.5 ~ 8 1.5 8 0.08 90 force @a
schedule function rb:start_sequence_d 40t
