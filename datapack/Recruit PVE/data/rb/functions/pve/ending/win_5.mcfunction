title @a times 5 80 30
title @a title {"text":"CASTLE VICTORIOUS","color":"gold","bold":true}
title @a subtitle {"text":"The kingdom remembers the defenders of Wave 100.","color":"yellow"}
playsound minecraft:ui.toast.challenge_complete master @a ~ ~ ~ 10000 1.1
function rb:pve/ending/win_burst_7
schedule function rb:pve/ending/win_burst_8 6t
schedule function rb:pve/ending/win_burst_9 12t
execute at @a run summon item ~0 ~1 ~2 {Item:{id:"minecraft:emerald_block",Count:1b},PickupDelay:30s,Motion:[0.0d,0.18d,0.0d]}
schedule function rb:pve/ending/win_6 40t
