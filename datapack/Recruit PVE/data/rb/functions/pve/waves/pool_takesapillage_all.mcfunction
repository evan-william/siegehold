# Takes A Pillage monsters from reference/takesapillage.json.
scoreboard players set #TakesPillagePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #TakesPillagePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #TakesPillagePick RNG 2
execute if score #TakesPillagePick RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon takesapillage:archer ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVETakesAPillage","PVERanged"],CustomName:'{"text":"Archer","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #TakesPillagePick RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon takesapillage:clay_golem ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVETakesAPillage","PVEMelee"],CustomName:'{"text":"Clay Golem","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #TakesPillagePick RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon takesapillage:legioner ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVETakesAPillage","PVEMelee"],CustomName:'{"text":"Legioner","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #TakesPillagePick RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon takesapillage:skirmisher ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVETakesAPillage","PVEMelee"],CustomName:'{"text":"Skirmisher","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
