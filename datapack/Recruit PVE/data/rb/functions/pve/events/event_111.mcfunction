# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"LIFESTEALER AMBUSH","color":"dark_red","bold":true}
title @a subtitle {"text":"A hungry thing reaches for the wounded.","color":"red"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"LIFESTEALER AMBUSH","color":"dark_red","bold":true},{"text":" - A hungry thing reaches for the wounded.","color":"red"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:lifestealer ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hungry Lifestealer","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:lifestealer ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hungry Lifestealer","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:lifestealer ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hungry Lifestealer","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:lifestealer ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Hungry Lifestealer","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:lifestealer_true_form ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:lifestealer_true_form ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:lifestealer_true_form ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:lifestealer_true_form ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] born_in_chaos_v1:lifesteal 25 0 false
effect give @e[team=Defender] born_in_chaos_v1:lifesteal 25 0 false
playsound minecraft:entity.zombie_villager.cure master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
