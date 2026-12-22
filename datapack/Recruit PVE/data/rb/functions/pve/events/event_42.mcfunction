# RB_EVENT_SCALE_V2
title @a times 5 55 15
title @a title {"text":"MYRMEX UNDER THE WALL","color":"green","bold":true}
title @a subtitle {"text":"An insect colony breaks beneath the defender line.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"MYRMEX UNDER THE WALL","color":"green","bold":true},{"text":" - An insect colony breaks beneath the defender line.","color":"gray"}]
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_worker ~4 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~2 ~ ~2 run summon iceandfire:myrmex_worker ~4 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_soldier ~-4 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~-2 ~ ~2 run summon iceandfire:myrmex_soldier ~-4 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_sentinel ~0 ~45 ~4 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~2 ~ ~-2 run summon iceandfire:myrmex_sentinel ~0 ~45 ~4 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
playsound minecraft:block.gravel.break master @a ~ ~ ~ 10000 0.4
# Mass wave upgrade: spawn count boosted
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_worker ~6 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~-2 ~ ~-2 run summon iceandfire:myrmex_worker ~6 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_worker ~-6 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~4 ~ ~0 run summon iceandfire:myrmex_worker ~-6 ~45 ~6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_soldier ~6 ~45 ~-6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~-4 ~ ~0 run summon iceandfire:myrmex_soldier ~6 ~45 ~-6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_soldier ~-6 ~45 ~-6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~0 ~ ~4 run summon iceandfire:myrmex_soldier ~-6 ~45 ~-6 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_sentinel ~9 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~0 ~ ~-4 run summon iceandfire:myrmex_sentinel ~9 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon iceandfire:myrmex_sentinel ~-9 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~2 ~ ~2 run summon iceandfire:myrmex_sentinel ~-9 ~45 ~0 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon born_in_chaos_v1:diamond_termite ~0 ~45 ~9 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~-2 ~ ~2 run summon born_in_chaos_v1:diamond_termite ~0 ~45 ~9 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] run summon born_in_chaos_v1:diamond_termite ~0 ~45 ~-9 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
execute at @e[team=Defender,type=!minecraft:item,type=!minecraft:armor_stand,limit=1,sort=random] positioned ~2 ~ ~-2 run summon born_in_chaos_v1:diamond_termite ~0 ~45 ~-9 {Tags:["PVEEnemy","RandomEventMob"],Motion:[0.0d,-0.8d,0.0d],PersistenceRequired:1b}
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
