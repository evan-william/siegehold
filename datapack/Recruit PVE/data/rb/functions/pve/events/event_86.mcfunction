# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"BONE PROCESSION","color":"dark_purple","bold":true}
title @a subtitle {"text":"Royal bones and dead guards enter the battle.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"BONE PROCESSION","color":"dark_purple","bold":true},{"text":" - Royal bones and dead guards enter the battle.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon wither_skeleton ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Royal Corpse Guard","color":"dark_purple","bold":true}',CustomNameVisible:1b,HandItems:[{id:"minecraft:stone_sword",Count:1b},{}],ArmorItems:[{},{},{id:"minecraft:chainmail_chestplate",Count:1b},{id:"minecraft:golden_helmet",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon wither_skeleton ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Royal Corpse Guard","color":"dark_purple","bold":true}',CustomNameVisible:1b,HandItems:[{id:"minecraft:stone_sword",Count:1b},{}],ArmorItems:[{},{},{id:"minecraft:chainmail_chestplate",Count:1b},{id:"minecraft:golden_helmet",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon wither_skeleton ~8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Royal Corpse Guard","color":"dark_purple","bold":true}',CustomNameVisible:1b,HandItems:[{id:"minecraft:stone_sword",Count:1b},{}],ArmorItems:[{},{},{id:"minecraft:chainmail_chestplate",Count:1b},{id:"minecraft:golden_helmet",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon witch ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon witch ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon witch ~-8 ~ ~8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Grave Necromancer","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Summoned Skeleton","color":"gray"}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon skeleton ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Summoned Skeleton","color":"gray"}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon skeleton ~8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Summoned Skeleton","color":"gray"}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Summoned Skeleton","color":"gray"}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon skeleton ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Summoned Skeleton","color":"gray"}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon skeleton ~-8 ~ ~-8 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Summoned Skeleton","color":"gray"}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon wither_skull ~0 ~3 ~0 {Tags:["PVEEnemy","RandomEventMob"],power:[0.0d,-0.5d,0.0d],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:wither 10 0 false
effect give @e[team=Defender] minecraft:wither 10 0 false
playsound minecraft:entity.wither.ambient master @a ~ ~ ~ 10000 0.8
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
