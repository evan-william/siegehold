scoreboard players set #MowziePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #MowziePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #MowziePick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #MowziePick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #MowziePick RNG 8
execute if predicate rb:chance_50 run scoreboard players add #MowziePick RNG 16
execute if score #MowziePick RNG matches 19.. run function rb:pve/waves/pool_mowzie_all
execute if score #MowziePick RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:foliaath ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon mowziesmobs:ferrous_wroughtnaut ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege","PVEBoss","PVELord"],PersistenceRequired:1b,active:1b,alwaysActive:1b}
execute if score #MowziePick RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:baby_foliaath ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthana ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthana_raptor ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 6 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthana_follower_raptor ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 7 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthana_follower_player ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 8 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthana_crane ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVERanged"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 9 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthana_crane_player ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVERanged"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 10 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:umvuthi ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege","PVEBoss","PVELord"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 11 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:frostmaw ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege","PVEBoss","PVELord"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 12 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:grottol ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 13 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:lantern ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 14 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:naga ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVERanged"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 15 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:sculptor ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege","PVEBoss"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 16 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:bluff ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVESiege"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 17 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:elokosa_howler ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
execute if score #MowziePick RNG matches 18 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:elokosa_follower_howler ~ ~ ~ {Tags:["PVEEnemy","PVEMowzie","PVEMelee"],PersistenceRequired:1b}
