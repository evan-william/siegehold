playsound minecraft:entity.firework_rocket.large_blast master @a ~ ~ ~ 10000 0.85
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 0.9
function rb:pve/ending/win_burst_4
schedule function rb:pve/ending/win_burst_5 6t
schedule function rb:pve/ending/win_burst_6 12t
execute at @a run particle minecraft:happy_villager ~ ~1.4 ~ 8 2 8 0.08 120 force @a
execute at @a run summon item ~-1 ~1 ~1 {Item:{id:"minecraft:emerald",Count:10b},PickupDelay:20s,Motion:[0.0d,0.2d,0.0d]}
schedule function rb:pve/ending/win_4 35t
