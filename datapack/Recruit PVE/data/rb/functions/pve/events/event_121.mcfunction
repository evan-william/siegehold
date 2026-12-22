title @a times 5 60 15
title @a title {"text":"TRIPLE DRAGON OMEN","color":"dark_red","bold":true}
title @a subtitle {"text":"Fire, ice, and lightning answer at once.","color":"gold"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"TRIPLE DRAGON OMEN","color":"dark_red","bold":true},{"text":" - Fire, ice, and lightning answer at once.","color":"gold"}]
gamerule mobGriefing false
gamerule doFireTick false
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~12 ~10 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Tri-Omen Fire Dragon","color":"red","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~-12 ~10 ~0 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Tri-Omen Ice Dragon","color":"aqua","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~0 ~10 ~12 {Tags:["PVEFreshDragon","PVEEnemy","RandomEventMob","PVEBoss","PVEFlying","EventDragon"],CustomName:'{"text":"Tri-Omen Storm Dragon","color":"blue","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b,AgeTicks:1200000,Variant:0}
effect give @e[type=iceandfire:fire_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:ice_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:lightning_dragon,tag=EventDragon] minecraft:health_boost 1000000 39 true
effect give @e[type=iceandfire:fire_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
effect give @e[type=iceandfire:ice_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
effect give @e[type=iceandfire:lightning_dragon,tag=EventDragon] minecraft:instant_health 10 40 true
effect give @e[tag=PVEEnemy] minecraft:glowing 25 0 false
effect give @e[team=Defender] minecraft:glowing 25 0 false
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.5
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
