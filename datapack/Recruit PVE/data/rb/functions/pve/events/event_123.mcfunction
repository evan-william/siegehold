# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"FROST-CHAOS COLLISION","color":"aqua","bold":true}
title @a subtitle {"text":"Ice sorcery and chaos bonecraft crash together.","color":"white"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"FROST-CHAOS COLLISION","color":"aqua","bold":true},{"text":" - Ice sorcery and chaos bonecraft crash together.","color":"white"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:cryomancer ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:cryomancer ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_lich ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon iceandfire:dread_lich ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon iceandfire:dread_lich ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:bonescaller ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:bonescaller ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:bonescaller ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_thrasher ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon born_in_chaos_v1:skeleton_thrasher ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon born_in_chaos_v1:skeleton_thrasher ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] irons_spellbooks:chilled 35 1 false
effect give @e[team=Defender] born_in_chaos_v1:bone_chilling 35 0 false
playsound minecraft:block.glass.break master @a ~ ~ ~ 10000 0.4
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
