playsound war_horns:hornofhope record @a ~ ~ ~ 10000 1.05
playsound minecraft:entity.player.levelup master @a ~ ~ ~ 10000 0.85
function rb:pve/ending/win_burst_1
schedule function rb:pve/ending/win_burst_2 6t
schedule function rb:pve/ending/win_burst_3 12t
execute at @a run particle minecraft:end_rod ~ ~2.4 ~ 12 4 12 0.08 180 force @a
execute at @a run summon item ~1 ~1 ~-1 {Item:{id:"minecraft:emerald",Count:10b},PickupDelay:20s,Motion:[0.0d,0.2d,0.0d]}
schedule function rb:pve/ending/win_3 35t
