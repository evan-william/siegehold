execute at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon minecraft:wither ~ ~4 ~ {Tags:["PVEEnemy","PVESiege","PVEBoss","PVELord","PVEWitherRare"],CustomName:'{"text":"Rare Wither","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
tellraw @a [{"text":"[Rare Enemy] ","color":"dark_red","bold":true},{"text":"Rare Wither has risen from Spawn C.","color":"dark_purple","bold":true}]
title @a subtitle [{"text":"Rare Wither entered the siege","color":"dark_purple","bold":true}]
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.65
playsound minecraft:event.raid.horn master @a ~ ~ ~ 10000 0.65
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 0.7
