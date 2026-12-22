# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"ROYAL DREAD JUDGMENT","color":"dark_purple","bold":true}
title @a subtitle {"text":"The Dread Queen sends armored executioners.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"ROYAL DREAD JUDGMENT","color":"dark_purple","bold":true},{"text":" - The Dread Queen sends armored executioners.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_lich ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Queen Envoy","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_lich ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Queen Envoy","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:dread_lich ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Queen Envoy","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:dread_lich ~0 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],CustomName:'{"text":"Dread Queen Envoy","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:dread_knight ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:dread_knight ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:dread_knight ~6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_knight ~-6 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.85d,0.0d],PersistenceRequired:1b}
effect give @a minecraft:darkness 10 0 true
playsound minecraft:entity.elder_guardian.curse master @a ~ ~ ~ 10000 0.6
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
