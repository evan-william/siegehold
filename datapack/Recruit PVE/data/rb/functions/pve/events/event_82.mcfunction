# RB_EVENT_SCALE_V2
title @a times 5 60 15
title @a title {"text":"CULTIST BLOOD COVEN","color":"dark_red","bold":true}
title @a subtitle {"text":"Cultists curse both armies with blood magic.","color":"red"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"CULTIST BLOOD COVEN","color":"dark_red","bold":true},{"text":" - Cultists curse both armies with blood magic.","color":"red"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon witch ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon witch ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon witch ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon witch ~6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon witch ~-6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon witch ~-6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon witch ~-6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon witch ~-6 ~ ~6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon witch ~6 ~ ~-6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon witch ~6 ~ ~-6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon witch ~6 ~ ~-6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon witch ~6 ~ ~-6 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Blood Coven Cultist","color":"dark_red","bold":true}',PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon evoker_fangs ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:wither 12 0 false
effect give @e[team=Defender] minecraft:wither 12 0 false
execute at @a[limit=1,sort=random] run particle minecraft:damage_indicator ~ ~1 ~ 10 2 10 0.12 80 force
effect give @a minecraft:darkness 8 0 true
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 1.2
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
