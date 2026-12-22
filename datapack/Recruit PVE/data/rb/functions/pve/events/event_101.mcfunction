# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"DREAD LICH WARHOST","color":"dark_aqua","bold":true}
title @a subtitle {"text":"Dread magic summons undead officers into the fight.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"DREAD LICH WARHOST","color":"dark_aqua","bold":true},{"text":" - Dread magic summons undead officers into the fight.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_lich ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Lich Marshal","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_lich ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Lich Marshal","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:dread_lich ~8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Dread Lich Marshal","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:dread_knight ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:dread_knight ~-8 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_thrall ~0 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:dread_thrall ~0 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:dread_thrall ~0 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_ghoul ~0 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:dread_ghoul ~0 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:dread_ghoul ~0 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_beast ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:dread_beast ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:dread_beast ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @a minecraft:darkness 10 0 true
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.7
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
