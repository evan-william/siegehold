# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"PLAGUE FOG","color":"dark_green","bold":true}
title @a subtitle {"text":"A poisonous fog rolls through every frontline.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"PLAGUE FOG","color":"dark_green","bold":true},{"text":" - A poisonous fog rolls through every frontline.","color":"gray"}]
execute at @e[tag=PVEEnemy,limit=6,sort=random] run summon irons_spellbooks:poison_cloud ~ ~ ~ {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[team=Defender,limit=6,sort=random] run summon irons_spellbooks:poison_cloud ~ ~ ~ {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:poison 16 0 true
effect give @e[team=Defender] minecraft:poison 16 0 true
# Mass wave upgrade: plague clouds expanded
execute at @e[tag=PVEEnemy,limit=4,sort=random] run summon irons_spellbooks:poison_cloud ~ ~ ~ {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[team=Defender,limit=4,sort=random] run summon irons_spellbooks:poison_cloud ~ ~ ~ {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~6 ~3 ~6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:corpse_fly ~6 ~3 ~6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~-6 ~3 ~-6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:corpse_fly ~-6 ~3 ~-6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:bloody_gadfly ~6 ~3 ~-6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:bloody_gadfly ~6 ~3 ~-6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~-6 ~3 ~6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:corpse_fly ~-6 ~3 ~6 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:bloody_gadfly ~8 ~3 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:bloody_gadfly ~8 ~3 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~-8 ~3 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:corpse_fly ~-8 ~3 ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:bloody_gadfly ~0 ~3 ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:bloody_gadfly ~0 ~3 ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
