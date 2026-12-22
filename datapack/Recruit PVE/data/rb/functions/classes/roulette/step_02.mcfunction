title @a[tag=PVEClassRoulette] subtitle {"text":"Storm Horn Herald","color":"aqua","bold":true}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.08
schedule function rb:classes/roulette/step_03 3t
