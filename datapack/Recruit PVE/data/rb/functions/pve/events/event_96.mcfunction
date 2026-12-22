title @a times 5 60 15
title @a title {"text":"FIRE DRAGON LOW PASS","color":"red","bold":true}
title @a subtitle {"text":"A fire dragon dives from the sky toward one army.","color":"gold"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"FIRE DRAGON LOW PASS","color":"red","bold":true},{"text":" - A fire dragon dives from the sky toward one army.","color":"gold"}]
gamerule mobGriefing false
gamerule doFireTick false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Cinderwing Raider","color":"red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Cinderwing Raider","color":"red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon minecraft:fireball ~3 ~45 ~3 {Tags:["RandomEventMob"],ExplosionPower:2b,Motion:[0.0d,-1.2d,0.0d],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:weakness 25 0 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Cinderwing Raider","color":"red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Cinderwing Raider","color":"red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon minecraft:fireball ~3 ~45 ~3 {Tags:["RandomEventMob"],ExplosionPower:2b,Motion:[0.0d,-1.2d,0.0d],PersistenceRequired:1b}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:weakness 25 0 false
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.7
effect give @e[type=iceandfire:fire_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:fire_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
