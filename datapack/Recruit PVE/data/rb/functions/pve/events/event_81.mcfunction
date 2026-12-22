# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"PRIESTLY FALSE BLESSING","color":"yellow","bold":true}
title @a subtitle {"text":"Holy light heals one side while blinding the other.","color":"white"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"PRIESTLY FALSE BLESSING","color":"yellow","bold":true},{"text":" - Holy light heals one side while blinding the other.","color":"white"}]
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:regeneration 25 1 false
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] irons_spellbooks:fortify 35 1 false
execute if score #EventSide RB_Event matches 1 run effect give @e[team=Defender] minecraft:glowing 30 0 false
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:regeneration 25 1 false
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] irons_spellbooks:fortify 35 1 false
execute if score #EventSide RB_Event matches 2 run effect give @e[tag=PVEEnemy] minecraft:glowing 30 0 false
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:priest ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Battlefield Priest","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
playsound minecraft:block.beacon.power_select master @a ~ ~ ~ 10000 1.3
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
