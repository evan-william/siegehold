scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 1..39 run particle minecraft:smoke ~ ~0.25 ~ 0.25 0.2 0.25 0.01 8 normal
execute if score @s Cooldown matches 1..39 run particle minecraft:campfire_cosy_smoke ~ ~0.25 ~ 0.08 0.05 0.08 0.01 2 normal
execute if score @s Cooldown matches 40.. run function rb:pve/buildings/mortar_explode
