# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"VOID-BONE CROSSING","color":"dark_purple","bold":true}
title @a subtitle {"text":"Void residue drags bones through the air.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"VOID-BONE CROSSING","color":"dark_purple","bold":true},{"text":" - Void residue drags bones through the air.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon endermite ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Bone","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon endermite ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Bone","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon endermite ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Bone","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon endermite ~5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Bone","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void-Touched Skeleton","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_bastardsword",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon skeleton ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void-Touched Skeleton","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_bastardsword",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon skeleton ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void-Touched Skeleton","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_bastardsword",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon skeleton ~-5 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void-Touched Skeleton","color":"dark_purple","bold":true}',Motion:[0.0d,-0.85d,0.0d],HandItems:[{id:"magistuarmory:iron_bastardsword",Count:1b},{}],PersistenceRequired:1b}
execute at @a[limit=1,sort=random] run particle minecraft:reverse_portal ~ ~3 ~ 10 4 10 0.12 160 force
effect give @a minecraft:levitation 3 0 false
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
