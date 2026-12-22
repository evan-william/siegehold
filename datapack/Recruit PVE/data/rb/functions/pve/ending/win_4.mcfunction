playsound war_horns:erebor record @a ~ ~ ~ 10000 1.0
playsound minecraft:entity.firework_rocket.twinkle_far master @a ~ ~ ~ 10000 0.95
execute at @a run summon minecraft:firework_rocket ~-3 ~1 ~-3 {LifeTime:30,FireworksItem:{id:"minecraft:firework_rocket",Count:1b,tag:{Fireworks:{Flight:2b,Explosions:[{Type:2b,Flicker:0b,Trail:1b,Colors:[I;11743532,2437522,8073150,14188952,4312372,14602026,15435844],FadeColors:[I;11743532,2437522,8073150,14188952,4312372,14602026,15435844]}]}}}}
execute at @a run particle minecraft:firework ~ ~3 ~ 2 2.5 2 0.12 80 force @a
execute at @a run particle minecraft:end_rod ~ ~2 ~ 1.5 2 1.5 0.08 50 force @a
execute at @a run particle minecraft:firework ~ ~2.2 ~ 14 4 14 0.08 200 force @a
execute at @a run summon item ~2 ~1 ~0 {Item:{id:"minecraft:emerald",Count:10b},PickupDelay:20s,Motion:[0.0d,0.2d,0.0d]}
schedule function rb:pve/ending/win_5 25t
