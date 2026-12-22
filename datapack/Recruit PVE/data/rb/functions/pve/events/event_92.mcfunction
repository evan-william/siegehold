# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"ABYSSAL SHROUD LOTTERY","color":"dark_purple","bold":true}
title @a subtitle {"text":"One side vanishes under forbidden protection.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"ABYSSAL SHROUD LOTTERY","color":"dark_purple","bold":true},{"text":" - One side vanishes under forbidden protection.","color":"gray"}]
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] irons_spellbooks:abyssal_shroud 22 0 false
execute if score #EventSide RB_Event matches 1 run effect give @e[team=Defender] irons_spellbooks:guided 25 0 false
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] irons_spellbooks:abyssal_shroud 22 0 false
execute if score #EventSide RB_Event matches 2 run effect give @e[tag=PVEEnemy] irons_spellbooks:guided 25 0 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:wisp ~3 ~2 ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:wisp ~3 ~2 ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:wisp ~3 ~2 ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:wisp ~3 ~2 ~3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:wisp ~-3 ~2 ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:wisp ~-3 ~2 ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:wisp ~-3 ~2 ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:wisp ~-3 ~2 ~-3 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
playsound minecraft:entity.enderman.teleport master @a ~ ~ ~ 10000 0.65
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
