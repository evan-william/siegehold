# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"SUNBEAM JUDGEMENT","color":"yellow","bold":true}
title @a subtitle {"text":"Holy beams burn through the strongest cluster.","color":"gold"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"SUNBEAM JUDGEMENT","color":"yellow","bold":true},{"text":" - Holy beams burn through the strongest cluster.","color":"gold"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Judgement Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:priest ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Judgement Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:priest ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Judgement Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:priest ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Judgement Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:priest ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:priest ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:priest ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:apothecarist ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon irons_spellbooks:apothecarist ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon irons_spellbooks:apothecarist ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:apothecarist ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:glowing 25 0 false
effect give @e[team=Defender] minecraft:glowing 25 0 false
playsound minecraft:block.beacon.ambient master @a ~ ~ ~ 10000 1.6
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
