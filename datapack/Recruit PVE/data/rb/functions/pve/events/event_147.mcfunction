# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"BATTLEFIELD GRAVE TAX","color":"green","bold":true}
title @a subtitle {"text":"Krampus collectors arrive with undead accountants.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"BATTLEFIELD GRAVE TAX","color":"green","bold":true},{"text":" - Krampus collectors arrive with undead accountants.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:krampus ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:krampus ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:krampus ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:krampus ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:krampus_henchman ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:krampus_henchman ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:krampus_henchman ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:krampus_henchman ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon zombie ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Undead Tax Guard","color":"green","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_heavymace",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon zombie ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Undead Tax Guard","color":"green","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_heavymace",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon zombie ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Undead Tax Guard","color":"green","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_heavymace",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon zombie ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Undead Tax Guard","color":"green","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_heavymace",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~ ~2 ~ {Item:{id:"minecraft:emerald",Count:6b}}
playsound minecraft:block.note_block.bit master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
