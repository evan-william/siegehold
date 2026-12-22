scoreboard players set #IceFirePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #IceFirePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #IceFirePick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #IceFirePick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #IceFirePick RNG 8
execute if predicate rb:chance_50 run scoreboard players add #IceFirePick RNG 16
execute if score #IceFirePick RNG matches 32.. run function rb:pve/waves/pool_iceandfire_all
execute if score #IceFirePick RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~ ~8 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEFlying","PVEBoss"],PersistenceRequired:1b,AgeTicks:1200000}
execute if score #IceFirePick RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~ ~8 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEFlying","PVEBoss"],PersistenceRequired:1b,AgeTicks:1200000}
execute if score #IceFirePick RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~ ~8 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEFlying","PVEBoss"],PersistenceRequired:1b,AgeTicks:1200000}
execute if score #IceFirePick RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hippogryph ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stone_statue ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 6 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:gorgon ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 7 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:pixie ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 8 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 9 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:siren ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 10 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hippocampus ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 11 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:deathworm ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 12 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cockatrice ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 13 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stymphalian_bird ~ ~8 ~ {Tags:["PVEEnemy","PVEFlying","PVEBoss"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 14 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:troll ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 15 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_worker ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 16 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_soldier ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 17 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_sentinel ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 18 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_royal ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 19 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_swarmer ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 20 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:amphithere ~ ~8 ~ {Tags:["PVEEnemy","PVEFlying","PVEBoss"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 21 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:sea_serpent ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 22 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_thrall ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 23 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_ghoul ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 24 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_beast ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 25 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_scuttler ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 26 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_lich ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 27 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 28 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_horse ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 29 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~ ~ ~ {Tags:["PVEFreshDragon","PVEEnemy","PVESiege","PVEBoss"],PersistenceRequired:1b,AgeTicks:1200000}
execute if score #IceFirePick RNG matches 30 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hydra ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss"],PersistenceRequired:1b}
execute if score #IceFirePick RNG matches 31 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ghost ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
