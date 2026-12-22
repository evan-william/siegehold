# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"ALLIANCE ARCHERS","color":"aqua","bold":true}
title @a subtitle {"text":"The defenders receive trained ranged support.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"ALLIANCE ARCHERS","color":"aqua","bold":true},{"text":" - The defenders receive trained ranged support.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:bowman ~2 ~ ~2 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Alliance Bowman","color":"blue","bold":true}',Team:"Defender",HandItems:[{id:"minecraft:bow",Count:1b,tag:{Tags:["PVEEnemy","RandomEventMob"],Enchantments:[{id:"minecraft:power",lvl:2s}]}},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon recruits:bowman ~2 ~ ~2 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Alliance Bowman","color":"blue","bold":true}',Team:"Defender",HandItems:[{id:"minecraft:bow",Count:1b,tag:{Tags:["PVEEnemy","RandomEventMob"],Enchantments:[{id:"minecraft:power",lvl:2s}]}},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:crossbowman ~-2 ~ ~2 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Alliance Arbalest","color":"blue","bold":true}',Team:"Defender",HandItems:[{id:"minecraft:crossbow",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon recruits:crossbowman ~-2 ~ ~2 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Alliance Arbalest","color":"blue","bold":true}',Team:"Defender",HandItems:[{id:"minecraft:crossbow",Count:1b},{}],PersistenceRequired:1b}
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 1.0
# Impact upgrade: 75-event expansion
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:bowman ~4 ~ ~-4 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Storm Bowman","color":"aqua","bold":true}',Team:"Defender",HandItems:[{id:"minecraft:bow",Count:1b,tag:{Tags:["PVEEnemy","RandomEventMob"],Enchantments:[{id:"minecraft:power",lvl:3s}]}},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon recruits:bowman ~4 ~ ~-4 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Storm Bowman","color":"aqua","bold":true}',Team:"Defender",HandItems:[{id:"minecraft:bow",Count:1b,tag:{Tags:["PVEEnemy","RandomEventMob"],Enchantments:[{id:"minecraft:power",lvl:3s}]}},{}],PersistenceRequired:1b}
effect give @e[tag=PVEAllyEvent] minecraft:speed 50 0 true
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~0 ~ ~7 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Alliance Guard","color":"blue","bold":true}',Team:"Defender",HandItems:[{id:"magistuarmory:iron_shortsword",Count:1b},{id:"minecraft:shield",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon recruits:recruit ~0 ~ ~7 {Tags:["RandomEventMob","PVEAllyEvent","PVEDefender"],CustomName:'{"text":"Defender Alliance Guard","color":"blue","bold":true}',Team:"Defender",HandItems:[{id:"magistuarmory:iron_shortsword",Count:1b},{id:"minecraft:shield",Count:1b}],PersistenceRequired:1b}
# Mass wave upgrade: spawn count boosted
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:bowman ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon recruits:bowman ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:bowman ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon recruits:bowman ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:crossbowman ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon recruits:crossbowman ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit_shieldman ~-4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon recruits:recruit_shieldman ~-4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:horseman ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon recruits:horseman ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon recruits:recruit ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEAllyEvent] minecraft:strength 45 0 true
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
