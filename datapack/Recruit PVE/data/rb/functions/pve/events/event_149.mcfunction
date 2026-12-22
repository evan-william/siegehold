# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"SUPREME BONESCALLER OMEN","color":"dark_purple","bold":true}
title @a subtitle {"text":"A supreme caller pulls the battlefield bones together.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"SUPREME BONESCALLER OMEN","color":"dark_purple","bold":true},{"text":" - A supreme caller pulls the battlefield bones together.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:supreme_bonescaller ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Supreme Battlefield Bonescaller","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:supreme_bonescaller ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Supreme Battlefield Bonescaller","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:supreme_bonescaller ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Supreme Battlefield Bonescaller","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:supreme_bonescaller ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Supreme Battlefield Bonescaller","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_thrasher ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:skeleton_thrasher ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:skeleton_thrasher ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:skeleton_thrasher ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_thrasher ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:skeleton_thrasher ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon born_in_chaos_v1:skeleton_thrasher ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:skeleton_thrasher ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
effect give @a minecraft:darkness 8 0 true
playsound minecraft:entity.warden.roar master @a ~ ~ ~ 10000 0.75
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
