title @a[tag=PVEClassRoulette] title {"text":"CLASS LOCKED","color":"gold","bold":true}
execute as @a[tag=PVEClassRoulette] at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.9 1.0
execute as @a[tag=PVEClassRoulette] at @s run function rb:classes/random_award
tag @a[tag=PVEClassRoulette] remove PVEAutoRandomClass
tag @a[tag=PVEClassRoulette] remove PVEClassRoulette
scoreboard players set #ClassRouletteActive PVE_Timer 0
