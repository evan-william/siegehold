title @a[tag=PVEClassRoulette] subtitle {"text":"Fates Beacon Keeper","color":"light_purple","bold":true}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.32
schedule function rb:classes/roulette/step_06 4t
