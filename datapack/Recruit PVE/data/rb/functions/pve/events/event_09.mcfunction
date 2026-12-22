# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"RAIDERS' SURGE","color":"dark_red","bold":true}
title @a subtitle {"text":"The enemy receives fresh frontline raiders.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"RAIDERS' SURGE","color":"dark_red","bold":true},{"text":" - The enemy receives fresh frontline raiders.","color":"gray"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~2 ~ ~2 {Tags:["RandomEventMob","Enemy_Recruit","PVEEnemy"],CustomName:'{"text":"Enemy Raider","color":"red","bold":true}',Team:"Attacker",ArmorItems:[{id:"magistuarmory:platemail_boots",Count:1b},{id:"magistuarmory:platemail_leggings",Count:1b},{id:"magistuarmory:platemail_chestplate",Count:1b},{id:"magistuarmory:kettlehat",Count:1b}],HandItems:[{id:"simplyswords:iron_spear",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon recruits:recruit ~2 ~ ~2 {Tags:["RandomEventMob","Enemy_Recruit","PVEEnemy"],CustomName:'{"text":"Enemy Raider","color":"red","bold":true}',Team:"Attacker",ArmorItems:[{id:"magistuarmory:platemail_boots",Count:1b},{id:"magistuarmory:platemail_leggings",Count:1b},{id:"magistuarmory:platemail_chestplate",Count:1b},{id:"magistuarmory:kettlehat",Count:1b}],HandItems:[{id:"simplyswords:iron_spear",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit_shieldman ~-2 ~ ~2 {Tags:["RandomEventMob","Enemy_Knight","PVEEnemy"],CustomName:'{"text":"Enemy Shield Raider","color":"red","bold":true}',Team:"Attacker",HandItems:[{id:"magistuarmory:iron_shortsword",Count:1b},{id:"magistuarmory:iron_heatershield",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon recruits:recruit_shieldman ~-2 ~ ~2 {Tags:["RandomEventMob","Enemy_Knight","PVEEnemy"],CustomName:'{"text":"Enemy Shield Raider","color":"red","bold":true}',Team:"Attacker",HandItems:[{id:"magistuarmory:iron_shortsword",Count:1b},{id:"magistuarmory:iron_heatershield",Count:1b}],PersistenceRequired:1b}
playsound minecraft:entity.vindicator.celebrate master @a ~ ~ ~ 10000 0.7
# Impact upgrade: 75-event expansion
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~4 ~ ~-4 {Tags:["RandomEventMob","Enemy_Recruit","PVEEnemy"],CustomName:'{"text":"Enemy Pike Breaker","color":"red","bold":true}',Team:"Attacker",HandItems:[{id:"magistuarmory:iron_pike",Count:1b},{}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon recruits:recruit ~4 ~ ~-4 {Tags:["RandomEventMob","Enemy_Recruit","PVEEnemy"],CustomName:'{"text":"Enemy Pike Breaker","color":"red","bold":true}',Team:"Attacker",HandItems:[{id:"magistuarmory:iron_pike",Count:1b},{}],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:strength 45 0 true
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit_shieldman ~0 ~ ~7 {Tags:["RandomEventMob","Enemy_Knight","PVEEnemy"],CustomName:'{"text":"Enemy Breaker Guard","color":"red","bold":true}',Team:"Attacker",HandItems:[{id:"magistuarmory:iron_shortsword",Count:1b},{id:"minecraft:shield",Count:1b}],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon recruits:recruit_shieldman ~0 ~ ~7 {Tags:["RandomEventMob","Enemy_Knight","PVEEnemy"],CustomName:'{"text":"Enemy Breaker Guard","color":"red","bold":true}',Team:"Attacker",HandItems:[{id:"magistuarmory:iron_shortsword",Count:1b},{id:"minecraft:shield",Count:1b}],PersistenceRequired:1b}
# Mass wave upgrade: spawn count boosted
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon recruits:recruit ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit_shieldman ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon recruits:recruit_shieldman ~-4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:horseman ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon recruits:horseman ~4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:bowman ~-4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon recruits:bowman ~-4 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:crossbowman ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon recruits:crossbowman ~7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:nomad ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon recruits:nomad ~-7 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:speed 45 0 true
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
