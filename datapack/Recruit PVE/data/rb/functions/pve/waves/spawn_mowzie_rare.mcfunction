execute at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon mowziesmobs:ferrous_wroughtnaut ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege","PVEBoss","PVELord","PVEWroughtnautRare"],PersistenceRequired:1b,active:1b,alwaysActive:1b,CustomName:'{"text":"Rare Ferrous Wroughtnaut","color":"dark_red","bold":true}',CustomNameVisible:1b}
tellraw @a [{"text":"[Rare Enemy] ","color":"dark_red","bold":true},{"text":"Rare Ferrous Wroughtnaut has entered the siege.","color":"gold"}]
title @a subtitle [{"text":"Rare Lord entered the siege","color":"dark_red","bold":true}]
playsound mowziesmobs:wroughtnaut.release1 master @a ~ ~ ~ 10000 0.7
playsound minecraft:event.raid.horn master @a ~ ~ ~ 10000 0.65
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 0.7
