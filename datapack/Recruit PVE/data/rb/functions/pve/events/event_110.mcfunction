# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"DARK VORTEX BLOOM","color":"dark_purple","bold":true}
title @a subtitle {"text":"A chaos vortex pulls fear into both armies.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"DARK VORTEX BLOOM","color":"dark_purple","bold":true},{"text":" - A chaos vortex pulls fear into both armies.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:dark_vortex ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dark Vortex Bloom","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:dark_vortex ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dark Vortex Bloom","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:dark_vortex ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dark Vortex Bloom","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:dark_vortex ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dark Vortex Bloom","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:seared_spirit ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:seared_spirit ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:seared_spirit ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:seared_spirit ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:restless_spirit ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:restless_spirit ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon born_in_chaos_v1:restless_spirit ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:restless_spirit ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] born_in_chaos_v1:obsession 30 0 false
effect give @e[team=Defender] born_in_chaos_v1:obsession 30 0 false
playsound minecraft:block.sculk_shrieker.shriek master @a ~ ~ ~ 10000 0.65
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
