playsound minecraft:entity.firework_rocket.large_blast_far master @a ~ ~ ~ 10000 0.95
playsound minecraft:entity.player.levelup master @a ~ ~ ~ 10000 1.2
function rb:pve/ending/win_burst_13
schedule function rb:pve/ending/win_burst_14 6t
schedule function rb:pve/ending/win_burst_15 12t
schedule function rb:pve/ending/win_burst_16 18t
execute at @a run particle minecraft:end_rod ~ ~2.2 ~ 18 5 18 0.08 260 force @a
execute at @a run particle minecraft:totem_of_undying ~ ~1.4 ~ 6 3 6 0.18 220 force @a
give @a[team=Defender] minecraft:emerald_block 4
tellraw @a [{"text":"[Siege Cleared] ","color":"gold","bold":true},{"text":"Final reward delivered. The celebration ends, but the castle still stands.","color":"yellow"}]
schedule function rb:pve/ending/win_9 60t
