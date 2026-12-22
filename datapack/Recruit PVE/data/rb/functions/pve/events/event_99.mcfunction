# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"MYRMEX HIVE BREACH","color":"green","bold":true}
title @a subtitle {"text":"A hive column erupts beside one army.","color":"dark_green"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"MYRMEX HIVE BREACH","color":"green","bold":true},{"text":" - A hive column erupts beside one army.","color":"dark_green"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_soldier ~7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hive Vanguard","color":"green","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:myrmex_soldier ~7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hive Vanguard","color":"green","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_worker ~-7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:myrmex_worker ~-7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_sentinel ~0 ~45 ~7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:myrmex_sentinel ~0 ~45 ~7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_swarmer ~0 ~45 ~-7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:myrmex_swarmer ~0 ~45 ~-7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_soldier ~7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hive Vanguard","color":"green","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:myrmex_soldier ~7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hive Vanguard","color":"green","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_worker ~-7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:myrmex_worker ~-7 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_sentinel ~0 ~45 ~7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:myrmex_sentinel ~0 ~45 ~7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_swarmer ~0 ~45 ~-7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:myrmex_swarmer ~0 ~45 ~-7 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
playsound minecraft:entity.spider.step master @a ~ ~ ~ 10000 0.5
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
