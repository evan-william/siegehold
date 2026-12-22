title @a times 5 55 15
title @a title {"text":"WAR DRUMS","color":"gold","bold":true}
title @a subtitle {"text":"Every army accelerates into a brutal clash.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"WAR DRUMS","color":"gold","bold":true},{"text":" - Every army accelerates into a brutal clash.","color":"gray"}]
effect give @e[tag=PVEEnemy] minecraft:speed 60 1 true
effect give @e[team=Defender] minecraft:speed 60 1 true
effect give @e[tag=PVEEnemy] minecraft:speed 60 1 true
effect give @e[tag=PVEEnemy] minecraft:strength 60 0 true
effect give @e[team=Defender] minecraft:strength 60 0 true
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 0.8
# Impact upgrade: 75-event expansion
effect give @e[tag=PVEEnemy] minecraft:haste 45 1 true
effect give @e[team=Defender] minecraft:haste 45 1 true
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon lightning_bolt ~ ~ ~
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
