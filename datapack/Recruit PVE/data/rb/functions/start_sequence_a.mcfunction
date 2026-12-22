title @a times 0 28 8
effect give @a minecraft:blindness 4 1 true
effect give @a minecraft:darkness 4 0 true
effect give @a minecraft:slowness 4 1 true
title @a title {"text":"3","color":"white","bold":true}
title @a subtitle {"text":"The castle holds its breath.","color":"dark_gray","italic":true}
execute as @a at @s run playsound minecraft:entity.ender_dragon.growl master @s ~ ~ ~ 10000 0.45
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 10000 0.75
execute at @a run particle minecraft:ash ~ ~1.5 ~ 10 2 10 0.03 90 force @a
schedule function rb:start_sequence_b 40t
