tellraw @a [{"text":"[FINAL WAVE] ","color":"dark_red","bold":true},{"text":"Everything breaks against the castle now.","color":"red"}]
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~ ~12 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:frostmaw ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b,active:1b,alwaysActive:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~ ~14 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~ ~14 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hydra ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
