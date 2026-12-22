# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"BLOOD MOON CONVERGENCE","color":"dark_red","bold":true}
title @a subtitle {"text":"Cultists, lifestealers, and cursed bones share one night.","color":"red"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"BLOOD MOON CONVERGENCE","color":"dark_red","bold":true},{"text":" - Cultists, lifestealers, and cursed bones share one night.","color":"red"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon witch ~7 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon witch ~7 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon witch ~7 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon witch ~-7 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Moon Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon witch ~-7 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Moon Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon witch ~-7 ~ ~7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Moon Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:lifestealer_true_form ~7 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:lifestealer_true_form ~7 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:lifestealer_true_form ~7 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon wither_skeleton ~-7 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Cursed Corpse","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon wither_skeleton ~-7 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Cursed Corpse","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon wither_skeleton ~-7 ~ ~-7 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Cursed Corpse","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:wither 12 0 false
effect give @e[team=Defender] minecraft:weakness 45 0 false
execute at @a[limit=1,sort=random] run particle minecraft:damage_indicator ~ ~1 ~ 10 2 10 0.12 120 force
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
