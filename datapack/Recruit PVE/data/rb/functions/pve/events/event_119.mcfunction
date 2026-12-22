# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"MAGIC DEPLETION PLAGUE","color":"dark_aqua","bold":true}
title @a subtitle {"text":"Caster energy collapses across the whole battle.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"MAGIC DEPLETION PLAGUE","color":"dark_aqua","bold":true},{"text":" - Caster energy collapses across the whole battle.","color":"gray"}]
effect give @e[tag=PVEEnemy] born_in_chaos_v1:magic_depletion 55 1 false
effect give @e[team=Defender] born_in_chaos_v1:magic_depletion 55 1 false
effect give @e[tag=PVEEnemy] irons_spellbooks:blight 45 1 false
effect give @e[team=Defender] irons_spellbooks:blight 45 1 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:dark_vortex ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:dark_vortex ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:dark_vortex ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:dark_vortex ~5 ~ ~5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:black_hole ~-5 ~2 ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:black_hole ~-5 ~2 ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:black_hole ~-5 ~2 ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:black_hole ~-5 ~2 ~-5 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.4
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
