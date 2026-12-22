# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"NIGHTMARE STALKER HUNT","color":"dark_red","bold":true}
title @a subtitle {"text":"Something marks one side and starts chasing.","color":"red"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"NIGHTMARE STALKER HUNT","color":"dark_red","bold":true},{"text":" - Something marks one side and starts chasing.","color":"red"}]
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] born_in_chaos_v1:gaze_of_terror 35 0 false
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:nightmare_stalker ~9 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Marked Nightmare Stalker","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] born_in_chaos_v1:gaze_of_terror 35 0 false
playsound minecraft:entity.warden.roar master @a ~ ~ ~ 10000 0.65
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
