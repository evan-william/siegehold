# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"EMERALD STORM","color":"green","bold":true}
title @a subtitle {"text":"Supplies rain down, but raiders hear it.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"EMERALD STORM","color":"green","bold":true},{"text":" - Supplies rain down, but raiders hear it.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~ ~2 ~ {Item:{id:"minecraft:emerald",Count:14b}}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon item ~1 ~2 ~ {Item:{id:"minecraft:arrow",Count:32b}}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:crossbow",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon pillager ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:crossbow",Count:1b},{}],PersistenceRequired:1b}
playsound minecraft:entity.experience_orb.pickup master @a ~ ~ ~ 10000 1.0
# Impact upgrade: 75-event expansion
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_demoman ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~-6 ~3 ~-6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:corpse_fly ~-6 ~3 ~-6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
# Mass wave upgrade: spawn count boosted
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon vindicator ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon vindicator ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_demoman ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:corpse_fly ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon vindicator ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon vindicator ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_demoman ~5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:corpse_fly ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~9 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon vindicator ~-9 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon vindicator ~-9 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
