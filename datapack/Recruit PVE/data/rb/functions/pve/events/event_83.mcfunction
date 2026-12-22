# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"THUNDERSTORM SCRIPTURE","color":"blue","bold":true}
title @a subtitle {"text":"Lightning magic makes every formation dangerous.","color":"aqua"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"THUNDERSTORM SCRIPTURE","color":"blue","bold":true},{"text":" - Lightning magic makes every formation dangerous.","color":"aqua"}]
effect give @e[tag=PVEEnemy] irons_spellbooks:thunderstorm 22 0 false
effect give @e[team=Defender] irons_spellbooks:thunderstorm 22 0 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:archevoker ~5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:archevoker ~5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:archevoker ~5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:archevoker ~5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~-5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:cryomancer ~-5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:cryomancer ~-5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:cryomancer ~-5 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:archevoker ~0 ~0 ~5 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon irons_spellbooks:archevoker ~0 ~0 ~5 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon irons_spellbooks:archevoker ~0 ~0 ~5 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:archevoker ~0 ~0 ~5 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 0.7
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
