# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"MAGEHUNTER FIELD","color":"dark_aqua","bold":true}
title @a subtitle {"text":"Anti-magic pressure weakens both armies.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"MAGEHUNTER FIELD","color":"dark_aqua","bold":true},{"text":" - Anti-magic pressure weakens both armies.","color":"gray"}]
effect give @e[tag=PVEEnemy] irons_spellbooks:slowed 40 1 false
effect give @e[team=Defender] irons_spellbooks:slowed 40 1 false
effect give @e[tag=PVEEnemy] born_in_chaos_v1:magic_depletion 35 0 false
effect give @e[team=Defender] born_in_chaos_v1:magic_depletion 35 0 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:citadel_keeper ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Magehunter Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:citadel_keeper ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Magehunter Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:citadel_keeper ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Magehunter Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:citadel_keeper ~6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Magehunter Keeper","color":"dark_aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:citadel_keeper ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:citadel_keeper ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:citadel_keeper ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:citadel_keeper ~-6 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
