# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"HYDRA HEADS BREAK THROUGH","color":"dark_green","bold":true}
title @a subtitle {"text":"A many-headed horror floods the field with pressure.","color":"green"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"HYDRA HEADS BREAK THROUGH","color":"dark_green","bold":true},{"text":" - A many-headed horror floods the field with pressure.","color":"green"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hydra ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Hydra","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon iceandfire:hydra ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Hydra","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon iceandfire:hydra ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Hydra","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:hydra ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Hydra","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hydra_breath ~5 ~2 ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hydra_breath ~-5 ~2 ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:poison 12 0 false
effect give @e[team=Defender] minecraft:poison 12 0 false
playsound minecraft:entity.ravager.roar master @a ~ ~ ~ 10000 0.5
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
