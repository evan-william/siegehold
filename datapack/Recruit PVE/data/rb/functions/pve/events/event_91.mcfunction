# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"ICE SPIDER DEN OPENS","color":"aqua","bold":true}
title @a subtitle {"text":"The frozen nest cracks under the army lines.","color":"white"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"ICE SPIDER DEN OPENS","color":"aqua","bold":true},{"text":" - The frozen nest cracks under the army lines.","color":"white"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon cave_spider ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon cave_spider ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon cave_spider ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon cave_spider ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon cave_spider ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon cave_spider ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon cave_spider ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon cave_spider ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon cave_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon cave_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon cave_spider ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon cave_spider ~-5 ~ ~-5 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Ice Spider","color":"aqua","bold":true}',PersistenceRequired:1b}
effect give @a minecraft:slowness 20 0 false
execute at @a[limit=1,sort=random] run particle minecraft:snowflake ~ ~1 ~ 10 2 10 0.08 120 force
playsound minecraft:entity.spider.ambient master @a ~ ~ ~ 10000 0.45
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
