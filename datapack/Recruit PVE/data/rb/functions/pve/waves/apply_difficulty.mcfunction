execute if score #Difficulty PVE matches 1 run effect give @s minecraft:weakness 3 0 true
execute if score #Difficulty PVE matches 3.. run effect give @s minecraft:health_boost 999999 0 true
execute if score #Difficulty PVE matches 3.. run effect give @s minecraft:instant_health 1 0 true
execute if score #Difficulty PVE matches 4 run effect give @s minecraft:strength 999999 0 true
execute if score #Difficulty PVE matches 4 run effect give @s minecraft:speed 999999 0 true
execute if score #Difficulty PVE matches 5.. run effect give @s minecraft:resistance 999999 0 true
execute if score #Difficulty PVE matches 5.. run effect give @s minecraft:health_boost 999999 1 true
execute if score #Difficulty PVE matches 5.. run effect give @s minecraft:instant_health 1 1 true
function rb:pve/waves/wave_hp_scale
tag @s add PVEDiffApplied
