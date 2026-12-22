tag @s add PVEClassRoulette
title @s title {"text":"CLASS ROULETTE","color":"gold","bold":true}
title @s subtitle {"text":"Rolling your defender class...","color":"yellow"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.8 1.2
execute unless score #ClassRouletteActive PVE_Timer matches 1 run schedule function rb:classes/roulette/step_01 4t
scoreboard players set #ClassRouletteActive PVE_Timer 1
