# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"GORGON WAR GAZE","color":"dark_green","bold":true}
title @a subtitle {"text":"A petrifying hunter stalks the field.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"GORGON WAR GAZE","color":"dark_green","bold":true},{"text":" - A petrifying hunter stalks the field.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:gorgon ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"War Gorgon","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:gorgon ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"War Gorgon","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:gorgon ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"War Gorgon","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:gorgon ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"War Gorgon","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cockatrice ~-7 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:cockatrice ~-7 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:cockatrice ~-7 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:cockatrice ~-7 ~ ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cockatrice ~-7 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:cockatrice ~-7 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:cockatrice ~-7 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:cockatrice ~-7 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @a minecraft:blindness 8 0 false
effect give @e[tag=PVEEnemy] minecraft:slowness 20 1 false
effect give @e[team=Defender] minecraft:slowness 20 1 false
playsound minecraft:entity.enderman.stare master @a ~ ~ ~ 10000 0.6
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
