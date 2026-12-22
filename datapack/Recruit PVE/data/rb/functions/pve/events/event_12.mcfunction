title @a times 5 55 15
title @a title {"text":"GOLDEN HOUR","color":"yellow","bold":true}
title @a subtitle {"text":"Players receive a rare recovery window.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"GOLDEN HOUR","color":"yellow","bold":true},{"text":" - Players receive a rare recovery window.","color":"gray"}]
effect give @a minecraft:absorption 100 2 true
effect give @a minecraft:regeneration 35 1 true
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~ ~1 ~ {Item:{id:"minecraft:golden_carrot",Count:3b}}
playsound minecraft:item.totem.use master @a ~ ~ ~ 10000 1.0
# Impact upgrade: 75-event expansion
effect give @a born_in_chaos_v1:bone_barrier 80 0 true
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~ ~1 ~ {Item:{id:"minecraft:golden_apple",Count:1b}}
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
