title @a times 5 60 40
title @a subtitle {"text":"Defenders are routed. The siege report is final.","color":"dark_gray"}
playsound war_horns:dwellers record @a ~ ~ ~ 10000 0.5
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.45
playsound minecraft:block.deepslate.break master @a ~ ~ ~ 10000 0.6
execute at @a run particle minecraft:large_smoke ~ ~2 ~ 30 7 30 0.04 220 force @a
schedule function rb:pve/ending/lose_4 55t
