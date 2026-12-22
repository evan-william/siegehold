# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"CRYOMANCER WHITEOUT","color":"aqua","bold":true}
title @a subtitle {"text":"A frost circle locks one army in killing cold.","color":"white"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"CRYOMANCER WHITEOUT","color":"aqua","bold":true},{"text":" - A frost circle locks one army in killing cold.","color":"white"}]
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~7 ~ ~2 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Whiteout Cryomancer","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:cryomancer ~7 ~ ~2 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Whiteout Cryomancer","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~-7 ~ ~-2 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:cryomancer ~-7 ~ ~-2 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:ice_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:ice_spider ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~0 ~ ~6 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:cryomancer ~0 ~ ~6 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] irons_spellbooks:chilled 45 1 false
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~7 ~ ~2 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Whiteout Cryomancer","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:cryomancer ~7 ~ ~2 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Whiteout Cryomancer","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~-7 ~ ~-2 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon irons_spellbooks:cryomancer ~-7 ~ ~-2 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon irons_spellbooks:ice_spider ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:ice_spider ~-5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~0 ~ ~6 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:cryomancer ~0 ~ ~6 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] irons_spellbooks:chilled 45 1 false
playsound minecraft:block.glass.break master @a ~ ~ ~ 10000 0.45
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
