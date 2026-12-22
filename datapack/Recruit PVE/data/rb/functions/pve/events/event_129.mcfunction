# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"HEADLESS LORD CHARGE","color":"dark_red","bold":true}
title @a subtitle {"text":"Headless nobles and felsteeds crash from above.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"HEADLESS LORD CHARGE","color":"dark_red","bold":true},{"text":" - Headless nobles and felsteeds crash from above.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:lord_the_headless ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Lord","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:lord_the_headless ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Lord","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:lord_the_headless ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Lord","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:lord_the_headless ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Lord","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:sir_the_headless ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Sir","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:sir_the_headless ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Sir","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:sir_the_headless ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Sir","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:sir_the_headless ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Undead Sir","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:felsteed ~0 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:felsteed ~0 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon born_in_chaos_v1:felsteed ~0 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:felsteed ~0 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
playsound minecraft:entity.horse.angry master @a ~ ~ ~ 10000 0.6
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
