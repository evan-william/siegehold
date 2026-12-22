# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"APOTHECARIST GAS RAID","color":"green","bold":true}
title @a subtitle {"text":"Poison clouds burst into one army's backline.","color":"dark_green"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"APOTHECARIST GAS RAID","color":"green","bold":true},{"text":" - Poison clouds burst into one army's backline.","color":"dark_green"}]
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:poison_cloud ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:poison_cloud ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:poison 18 0 false
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:apothecarist ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Gas Apothecarist","color":"green","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:poison_cloud ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:poison_cloud ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:poison 18 0 false
playsound minecraft:entity.witch.throw master @a ~ ~ ~ 10000 0.7
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
