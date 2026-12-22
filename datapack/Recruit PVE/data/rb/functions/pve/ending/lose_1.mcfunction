title @a times 5 55 25
title @a title {"text":"THE CROWN HAS FALLEN","color":"dark_red","bold":true}
title @a subtitle {"text":"The horns answer from the dark.","color":"gray"}
playsound minecraft:entity.warden.sonic_boom master @a ~ ~ ~ 10000 0.45
playsound minecraft:entity.ravager.roar master @a ~ ~ ~ 10000 0.55
playsound war_horns:mordor record @a ~ ~ ~ 10000 0.65
execute at @a run particle minecraft:smoke ~ ~1.8 ~ 18 4 18 0.05 180 force @a
execute at @a run particle minecraft:soul_fire_flame ~ ~1.2 ~ 8 2 8 0.03 90 force @a
schedule function rb:pve/ending/lose_2 35t
