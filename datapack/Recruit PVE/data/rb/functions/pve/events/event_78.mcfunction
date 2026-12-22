# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"NECROMANCER BONE COURT","color":"dark_purple","bold":true}
title @a subtitle {"text":"Necromancers raise dead soldiers around one side.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"NECROMANCER BONE COURT","color":"dark_purple","bold":true},{"text":" - Necromancers raise dead soldiers around one side.","color":"gray"}]
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:necromancer ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Court Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:necromancer ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Court Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_zombie ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:summoned_zombie ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_skeleton ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:summoned_skeleton ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_skeleton ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:summoned_skeleton ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] irons_spellbooks:rend 45 1 false
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:necromancer ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Court Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:necromancer ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Court Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_zombie ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:summoned_zombie ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_skeleton ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon irons_spellbooks:summoned_skeleton ~0 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_skeleton ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon irons_spellbooks:summoned_skeleton ~0 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] irons_spellbooks:rend 45 1 false
playsound minecraft:entity.skeleton.ambient master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
