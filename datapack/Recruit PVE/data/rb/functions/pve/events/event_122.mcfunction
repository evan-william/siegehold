# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"NETHER-CITADEL COLLISION","color":"dark_red","bold":true}
title @a subtitle {"text":"Flame mages and ancient keepers collide mid-war.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"NETHER-CITADEL COLLISION","color":"dark_red","bold":true},{"text":" - Flame mages and ancient keepers collide mid-war.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon blaze ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Nether Pyromancer","color":"gold","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon blaze ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Nether Pyromancer","color":"gold","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon blaze ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Nether Pyromancer","color":"gold","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon wither_skeleton ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Citadel Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,HandItems:[{id:"minecraft:iron_sword",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon wither_skeleton ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Citadel Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,HandItems:[{id:"minecraft:iron_sword",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon wither_skeleton ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Citadel Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,HandItems:[{id:"minecraft:iron_sword",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:fallen_chaos_knight ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:fallen_chaos_knight ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:fallen_chaos_knight ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:seared_spirit ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:seared_spirit ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon born_in_chaos_v1:seared_spirit ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:weakness 20 0 false
effect give @e[team=Defender] minecraft:resistance 20 0 false
execute at @a[limit=1,sort=random] run particle minecraft:soul_fire_flame ~ ~1 ~ 10 2 10 0.1 120 force
playsound minecraft:block.respawn_anchor.charge master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
