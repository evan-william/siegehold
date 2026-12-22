title @a times 5 70 20
title @a subtitle {"text":"Victory fireworks are launching across the keep.","color":"gold","bold":true}
playsound minecraft:entity.firework_rocket.launch master @a ~ ~ ~ 10000 0.9
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.2
execute at @a run summon minecraft:firework_rocket ~ ~1 ~ {LifeTime:30,FireworksItem:{id:"minecraft:firework_rocket",Count:1b,tag:{Fireworks:{Flight:2b,Explosions:[{Type:2b,Flicker:0b,Trail:1b,Colors:[I;11743532,2437522,8073150,14188952,4312372,14602026,15435844],FadeColors:[I;11743532,2437522,8073150,14188952,4312372,14602026,15435844]}]}}}}
execute at @a run particle minecraft:firework ~ ~3 ~ 2 2.5 2 0.12 80 force @a
execute at @a run particle minecraft:end_rod ~ ~2 ~ 1.5 2 1.5 0.08 50 force @a
schedule function rb:pve/ending/win_burst_2 6t
execute at @a run particle minecraft:totem_of_undying ~ ~1.5 ~ 3 2 3 0.18 180 force @a
execute at @a run summon item ~ ~3 ~ {Item:{id:"minecraft:emerald",Count:12b},PickupDelay:20s,Motion:[0.0d,0.25d,0.0d]}
schedule function rb:pve/ending/win_2 35t
