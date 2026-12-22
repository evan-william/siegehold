# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"STYMPHALIAN ARROW STORM","color":"gray","bold":true}
title @a subtitle {"text":"Metal-winged birds rake both armies from above.","color":"white"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"STYMPHALIAN ARROW STORM","color":"gray","bold":true},{"text":" - Metal-winged birds rake both armies from above.","color":"white"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stymphalian_bird ~8 ~8 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:stymphalian_bird ~8 ~8 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:stymphalian_bird ~8 ~8 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stymphalian_bird ~-8 ~8 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:stymphalian_bird ~-8 ~8 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:stymphalian_bird ~-8 ~8 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stymphalian_bird ~0 ~8 ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:stymphalian_bird ~0 ~8 ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:stymphalian_bird ~0 ~8 ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stymphalian_bird ~0 ~8 ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:stymphalian_bird ~0 ~8 ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:stymphalian_bird ~0 ~8 ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] irons_spellbooks:guided 25 0 false
effect give @e[team=Defender] irons_spellbooks:guided 25 0 false
playsound minecraft:entity.phantom.ambient master @a ~ ~ ~ 10000 1.4
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
