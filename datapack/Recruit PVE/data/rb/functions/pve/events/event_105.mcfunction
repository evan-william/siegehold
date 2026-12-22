# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"CYCLOPS WAR STOMP","color":"gold","bold":true}
title @a subtitle {"text":"A giant smashes through the nearest formation.","color":"yellow"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"CYCLOPS WAR STOMP","color":"gold","bold":true},{"text":" - A giant smashes through the nearest formation.","color":"yellow"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:slowness 25 2 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon iceandfire:cyclops ~8 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Siege Cyclops","color":"gold","bold":true}',CustomNameVisible:1b,Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:slowness 25 2 false
playsound minecraft:entity.ravager.step master @a ~ ~ ~ 10000 0.45
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
