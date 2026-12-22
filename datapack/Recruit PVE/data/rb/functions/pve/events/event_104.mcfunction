# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"DREAD QUEEN DECREE","color":"dark_purple","bold":true}
title @a subtitle {"text":"A royal dread command weakens both armies.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"DREAD QUEEN DECREE","color":"dark_purple","bold":true},{"text":" - A royal dread command weakens both armies.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_lich ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Queen Herald","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_lich ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Queen Herald","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:dread_lich ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Queen Herald","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:dread_lich ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Queen Herald","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:dread_knight ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:dread_knight ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:dread_knight ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:dread_knight ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:dread_knight ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_knight ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:weakness 45 1 false
effect give @e[team=Defender] minecraft:weakness 45 1 false
effect give @a minecraft:darkness 10 0 true
playsound minecraft:entity.elder_guardian.curse master @a ~ ~ ~ 10000 0.7
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
