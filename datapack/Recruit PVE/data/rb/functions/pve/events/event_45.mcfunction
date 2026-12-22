# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"STORM-EATER","color":"yellow","bold":true}
title @a subtitle {"text":"A mature lightning dragon tears open a random enemy route.","color":"gray"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"STORM-EATER","color":"yellow","bold":true},{"text":" - A mature lightning dragon tears open a random enemy route.","color":"gray"}]
gamerule mobGriefing false
gamerule doFireTick false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~ ~45 ~ {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],Team:"Attacker",CustomName:'{"text":"Storm-Eater","color":"yellow","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:dark_vortex ~3 ~ ~3 {Tags:["PVEEnemy","RandomEventMob","PVESiege"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon born_in_chaos_v1:dark_vortex ~3 ~ ~3 {Tags:["PVEEnemy","RandomEventMob","PVESiege"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:dark_vortex ~3 ~ ~3 {Tags:["PVEEnemy","RandomEventMob","PVESiege"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon phantom ~-3 ~ ~3 {Tags:["PVEEnemy","RandomEventMob","PVESiege"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon phantom ~-3 ~ ~3 {Tags:["PVEEnemy","RandomEventMob","PVESiege"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon phantom ~-3 ~ ~3 {Tags:["PVEEnemy","RandomEventMob","PVESiege"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:phantom_creeper ~3 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon born_in_chaos_v1:phantom_creeper ~3 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon born_in_chaos_v1:phantom_creeper ~3 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon skeleton ~-3 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob","PVEMelee"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon skeleton ~-3 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob","PVEMelee"],Team:"Attacker",PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon skeleton ~-3 ~ ~-3 {Tags:["PVEEnemy","RandomEventMob","PVEMelee"],Team:"Attacker",PersistenceRequired:1b}
effect give @e[type=iceandfire:lightning_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:lightning_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.55
playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 0.8
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon lightning_bolt ~ ~ ~
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
