title @a times 5 55 15
title @a title {"text":"CALM BEFORE STORM","color":"white","bold":true}
title @a subtitle {"text":"The sky clears and everyone resupplies.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"CALM BEFORE STORM","color":"white","bold":true},{"text":" - The sky clears and everyone resupplies.","color":"gray"}]
weather clear 120
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~ ~2 ~ {Item:{id:"minecraft:emerald",Count:8b}}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~ ~2 ~ {Item:{id:"minecraft:cooked_beef",Count:8b}}
effect give @a minecraft:saturation 5 1 true
playsound minecraft:music_disc.wait master @a ~ ~ ~ 10000 1.2
# Impact upgrade: 75-event expansion
effect give @a born_in_chaos_v1:stimulation 45 0 true
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~1 ~2 ~ {Item:{id:"minecraft:arrow",Count:16b}}
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
