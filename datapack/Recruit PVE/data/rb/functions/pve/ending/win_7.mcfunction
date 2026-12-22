playsound war_horns:horn_sounds record @a ~ ~ ~ 10000 1.1
playsound minecraft:block.bell.resonate master @a ~ ~ ~ 10000 0.8
function rb:pve/ending/win_burst_10
schedule function rb:pve/ending/win_burst_11 6t
schedule function rb:pve/ending/win_burst_12 12t
execute at @a run summon item ~1 ~1 ~1 {Item:{id:"minecraft:emerald",Count:12b},PickupDelay:20s,Motion:[0.0d,0.2d,0.0d]}
schedule function rb:pve/ending/win_8 45t
