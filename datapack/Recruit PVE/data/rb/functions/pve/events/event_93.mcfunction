# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"EARTHQUAKE SIGIL","color":"dark_green","bold":true}
title @a subtitle {"text":"A rune stomps the center with arcane force.","color":"green"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"EARTHQUAKE SIGIL","color":"dark_green","bold":true},{"text":" - A rune stomps the center with arcane force.","color":"green"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:archevoker ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Earthquake Sage","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:archevoker ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Earthquake Sage","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:archevoker ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Earthquake Sage","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:archevoker ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],CustomName:'{"text":"Earthquake Sage","color":"dark_green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:citadel_keeper ~4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:citadel_keeper ~4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:citadel_keeper ~4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:citadel_keeper ~4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~-4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon irons_spellbooks:priest ~-4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon irons_spellbooks:priest ~-4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:priest ~-4 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:slowness 20 2 false
effect give @e[team=Defender] minecraft:slowness 20 2 false
playsound minecraft:entity.generic.explode master @a ~ ~ ~ 10000 0.6
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
