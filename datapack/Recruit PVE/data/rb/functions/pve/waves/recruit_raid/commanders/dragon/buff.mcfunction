scoreboard players set #DragonBuffCD PVE 1000
tellraw @a [{"text":"[Dragon Marshal] ","color":"dark_red","bold":true},{"text":"Wings above us. Blood beneath us. Break them in the name of the old flame.","color":"gold"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.dragon.buff_01 master @s ~ ~ ~ 10000 1
title @a subtitle [{"text":"DRAGON OATH RALLY","color":"red","bold":true},{"text":" - Wyrmforged troops surge forward","color":"gold"}]
playsound minecraft:item.goat_horn.sound.5 master @a ~ ~ ~ 10000 0.8
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.7
effect give @e[tag=PVEDragonRecruit] minecraft:speed 15 0 true
effect give @e[tag=PVEDragonRecruit] minecraft:resistance 15 0 true
effect give @e[tag=PVEDragonRecruit] minecraft:strength 15 0 true
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run particle minecraft:dragon_breath ~ ~2 ~ 5 2 5 0.08 220 force @a
