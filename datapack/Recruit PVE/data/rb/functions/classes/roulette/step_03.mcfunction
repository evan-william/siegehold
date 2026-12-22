title @a[tag=PVEClassRoulette] subtitle {"text":"Dread Lich","color":"dark_purple","bold":true}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.16
schedule function rb:classes/roulette/step_04 3t
