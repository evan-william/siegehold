# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"BLACK HOLE MISCAST","color":"dark_purple","bold":true}
title @a subtitle {"text":"A failed spell bends the middle of the battlefield.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"BLACK HOLE MISCAST","color":"dark_purple","bold":true},{"text":" - A failed spell bends the middle of the battlefield.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon armor_stand ~0 ~2 ~0 {Tags:["PVEEnemy","RandomEventMob"],Invisible:1b,Marker:1b,CustomName:'{"text":"Miscast Singularity","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon endermite ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon endermite ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon endermite ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon endermite ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon endermite ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon endermite ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon endermite ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon endermite ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon endermite ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon endermite ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon endermite ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon endermite ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Void Tentacle","color":"dark_purple","bold":true}',PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:levitation 4 0 false
effect give @e[team=Defender] minecraft:levitation 4 0 false
execute at @a[limit=1,sort=random] run particle minecraft:reverse_portal ~ ~1 ~ 10 3 10 0.15 160 force
playsound minecraft:block.end_portal_spawn master @a ~ ~ ~ 10000 0.45
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
