title @a[tag=PVEClassRoulette] subtitle {"text":"Abyss Hunter","color":"dark_aqua","bold":true}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.0
schedule function rb:classes/roulette/step_02 3t
