# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"MONSTER HORDE","color":"dark_green","bold":true}
title @a subtitle {"text":"A hostile pack pours into the battlefield.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"MONSTER HORDE","color":"dark_green","bold":true},{"text":" - A hostile pack pours into the battlefield.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon zombie ~6 ~ ~ {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:iron_sword",Count:1b},{}],ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon zombie ~6 ~ ~ {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:iron_sword",Count:1b},{}],ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~ ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:bow",Count:1b},{}],ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~-6 ~ ~ {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:crossbow",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon pillager ~-6 ~ ~ {Tags:["PVEEnemy","RandomEventMob"],HandItems:[{id:"minecraft:crossbow",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ravager ~ ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
playsound minecraft:entity.warden.roar master @a ~ ~ ~ 10000 1.4
# Impact upgrade: 75-event expansion
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:zombie_bruiser ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:zombie_bruiser ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_thrasher ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=RandomEventMob] minecraft:strength 45 0 true
# Mass wave upgrade: spawn count boosted
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon zombie ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon zombie ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon pillager ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ravager ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:zombie_bruiser ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:zombie_bruiser ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_thrasher ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon zombie ~5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon zombie ~5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon pillager ~9 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon pillager ~9 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ravager ~-9 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
