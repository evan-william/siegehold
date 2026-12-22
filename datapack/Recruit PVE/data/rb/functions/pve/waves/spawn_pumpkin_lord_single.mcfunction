execute at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon born_in_chaos_v1:lord_pumpkinhead_withouta_horse ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss","PVELord","PVERare"],CustomName:'{"text":"Rare Pumpkin Lord","color":"gold","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
tellraw @a [{"text":"[Rare Enemy] ","color":"dark_red","bold":true},{"text":"Rare Pumpkin Lord","color":"gold","bold":true},{"text":" is marching from Spawn C.","color":"gray"}]
playsound minecraft:event.raid.horn master @a ~ ~ ~ 10000 0.65
