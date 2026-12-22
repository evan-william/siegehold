# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"DREAD HORSEMAN FALL","color":"dark_purple","bold":true}
title @a subtitle {"text":"Dread riders fall through the storm.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"DREAD HORSEMAN FALL","color":"dark_purple","bold":true},{"text":" - Dread riders fall through the storm.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_horse ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_horse ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:dread_horse ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:dread_horse ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~6 ~46 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Horseman","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:dread_knight ~6 ~46 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Horseman","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:dread_knight ~6 ~46 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Horseman","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:dread_knight ~6 ~46 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Horseman","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
effect give @a minecraft:darkness 7 0 true
playsound minecraft:entity.skeleton_horse.ambient master @a ~ ~ ~ 10000 0.4
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
