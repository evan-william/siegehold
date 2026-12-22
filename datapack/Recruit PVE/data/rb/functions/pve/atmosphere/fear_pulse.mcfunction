title @s subtitle {"text":"Something powerful is close. Hold your nerve.","color":"dark_red","italic":true}
execute if predicate rb:chance_50 run title @s subtitle {"text":"The overwhelming strength of the enemy makes you tremble in fear.","color":"dark_red","italic":true}
execute if predicate rb:chance_10 run title @s subtitle {"text":"A crushing presence rolls over the battlefield.","color":"dark_purple","italic":true}
execute if predicate rb:chance_10 run title @s subtitle {"text":"Your hands shake, but the gate still stands.","color":"gray","italic":true}
effect give @s minecraft:darkness 2 0 true
effect give @s minecraft:weakness 2 0 true
playsound minecraft:block.note_block.basedrum master @s ~ ~ ~ 0.85 0.42
playsound minecraft:block.note_block.basedrum master @s ~ ~ ~ 0.55 0.62
playsound minecraft:entity.elder_guardian.curse master @s ~ ~ ~ 0.18 1.45
particle minecraft:large_smoke ~ ~1.1 ~ 1.3 0.5 1.3 0.02 10 force @s
