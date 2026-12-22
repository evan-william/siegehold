title @a times 5 60 15
title @a title {"text":"LIGHTNING DRAGON STORM","color":"blue","bold":true}
title @a subtitle {"text":"A storm dragon tears open the sky over one side.","color":"aqua"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"LIGHTNING DRAGON STORM","color":"blue","bold":true},{"text":" - A storm dragon tears open the sky over one side.","color":"aqua"}]
gamerule mobGriefing false
gamerule doFireTick false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Stormwing Raider","color":"blue","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Stormwing Raider","color":"blue","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute if score #EventSide RB_Event matches 1 at @e[tag=PVEEnemy,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon minecraft:lightning_bolt ~5 ~45 ~5
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:glowing 20 0 false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Stormwing Raider","color":"blue","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~0 ~45 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Stormwing Raider","color":"blue","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0,Motion:[0.0d,-0.8d,0.0d]}
execute if score #EventSide RB_Event matches 2 at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon minecraft:lightning_bolt ~5 ~45 ~5
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:glowing 20 0 false
playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 0.65
effect give @e[type=iceandfire:lightning_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:lightning_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
