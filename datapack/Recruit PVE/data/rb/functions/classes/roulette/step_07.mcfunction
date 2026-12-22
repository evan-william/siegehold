title @a[tag=PVEClassRoulette] subtitle {"text":"Velvet Cutpurse","color":"dark_red","bold":true}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.48
schedule function rb:classes/roulette/step_08 5t
