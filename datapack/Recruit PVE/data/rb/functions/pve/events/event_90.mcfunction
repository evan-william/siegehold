title @a times 5 60 15
title @a title {"text":"DRAGONFIRE SPELL RAIN","color":"red","bold":true}
title @a subtitle {"text":"Fire magic falls from above both armies.","color":"gold"}
tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"DRAGONFIRE SPELL RAIN","color":"red","bold":true},{"text":" - Fire magic falls from above both armies.","color":"gold"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon minecraft:fireball ~0 ~8 ~0 {Tags:["RandomEventMob"],ExplosionPower:2b,Motion:[0.0d,-1.4d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon minecraft:fireball ~6 ~8 ~2 {Tags:["RandomEventMob"],ExplosionPower:2b,Motion:[0.0d,-1.4d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon minecraft:fireball ~-6 ~8 ~-2 {Tags:["RandomEventMob"],ExplosionPower:2b,Motion:[0.0d,-1.4d,0.0d],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon area_effect_cloud ~4 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],Particle:"dragon_breath",Radius:5.0f,Duration:180,Effects:[{id:7b,Amplifier:0b,Duration:1}],PersistenceRequired:1b}
effect give @e[tag=PVEEnemy] minecraft:weakness 25 0 false
effect give @e[team=Defender] minecraft:weakness 25 0 false
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.9
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
