# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"PLAGUE CART COLLAPSE","color":"green","bold":true}
title @a subtitle {"text":"A rotting column bursts into poisonous troops.","color":"dark_green"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"PLAGUE CART COLLAPSE","color":"green","bold":true},{"text":" - A rotting column bursts into poisonous troops.","color":"dark_green"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:decaying_zombie ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:decaying_zombie ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:decaying_zombie ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:barrel_zombie ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:barrel_zombie ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:barrel_zombie ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:maggot ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:maggot ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:maggot ~0 ~45 ~5 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:corpse_fly ~0 ~45 ~-5 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:corpse_fly ~0 ~45 ~-5 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon born_in_chaos_v1:corpse_fly ~0 ~45 ~-5 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
effect give @a minecraft:poison 6 0 false
execute at @a[limit=1,sort=random] run particle minecraft:spore_blossom_air ~ ~2 ~ 12 3 12 0.05 120 force
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
