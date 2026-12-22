title @a[tag=PVEClassRoulette] title {"text":"LOCKING...","color":"gold","bold":true}
title @a[tag=PVEClassRoulette] subtitle {"text":"Your class is being chosen.","color":"yellow"}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:block.note_block.bell master @s ~ ~ ~ 0.9 0.8
schedule function rb:classes/roulette/final 12t
