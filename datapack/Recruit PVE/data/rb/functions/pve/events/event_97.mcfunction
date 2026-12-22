title @a times 5 60 15
title @a title {"text":"ICE DRAGON BLIZZARD","color":"aqua","bold":true}
title @a subtitle {"text":"A frost dragon drags winter across the army lines.","color":"white"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"ICE DRAGON BLIZZARD","color":"aqua","bold":true},{"text":" - A frost dragon drags winter across the army lines.","color":"white"}]
gamerule mobGriefing false
gamerule doFireTick false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Rimewing Raider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Rimewing Raider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute if score #EventSide RB_Event matches 1 at @e[tag=PVEEnemy,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon minecraft:snowball ~3 ~45 ~3 {Tags:["RandomEventMob"],Motion:[0.0d,-1.2d,0.0d]}
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:slowness 35 1 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Rimewing Raider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Rimewing Raider","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute if score #EventSide RB_Event matches 2 at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon minecraft:snowball ~3 ~45 ~3 {Tags:["RandomEventMob"],Motion:[0.0d,-1.2d,0.0d]}
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:slowness 35 1 false
playsound minecraft:block.glass.break master @a ~ ~ ~ 10000 0.35
execute at @a[limit=1,sort=random] run particle minecraft:snowflake ~ ~2 ~ 12 4 12 0.08 220 force
effect give @e[type=iceandfire:ice_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:ice_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
