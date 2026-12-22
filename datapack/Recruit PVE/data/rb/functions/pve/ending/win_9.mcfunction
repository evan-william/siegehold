title @a times 20 120 60
title @a title {"text":"THANKS FOR PLAYING","color":"gold","bold":true}
title @a subtitle {"text":"Creator: Rabpitz","color":"yellow","bold":true}
playsound minecraft:ui.toast.challenge_complete master @a ~ ~ ~ 10000 1.25
playsound minecraft:block.bell.use master @a ~ ~ ~ 10000 0.75
execute at @a run particle minecraft:firework ~ ~2.5 ~ 22 6 22 0.1 300 force @a
execute at @a run particle minecraft:totem_of_undying ~ ~1.6 ~ 5 3 5 0.16 220 force @a
function rb:pve/ending/win_burst_13
schedule function rb:pve/ending/win_burst_14 6t
schedule function rb:pve/ending/win_burst_15 12t
schedule function rb:pve/ending/win_burst_16 18t
schedule function rb:pve/ending/win_burst_17 24t
schedule function rb:pve/ending/win_burst_18 30t
schedule function rb:pve/ending/win_burst_19 36t
schedule function rb:pve/ending/win_burst_20 42t
schedule function rb:pve/ending/win_burst_21 48t
schedule function rb:pve/ending/win_burst_22 54t
schedule function rb:pve/ending/win_burst_23 60t
schedule function rb:pve/ending/win_burst_24 66t
