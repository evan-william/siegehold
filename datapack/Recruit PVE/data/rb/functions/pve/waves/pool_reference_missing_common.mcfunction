# Verified living entities that were absent from the older curated reference pools.
scoreboard players set #RefMissingCommon RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RefMissingCommon RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RefMissingCommon RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RefMissingCommon RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RefMissingCommon RNG 8
execute if score #RefMissingCommon RNG matches 14.. run function rb:pve/waves/pool_reference_missing_common
execute if score #RefMissingCommon RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:igniter ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:engineer ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:beeper ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:sniper ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:poker ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 6 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:illashooter ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 7 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:funnybone ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 8 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:imp ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 9 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon graveyard:ghoul ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEUndead","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 10 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon graveyard:ghoul ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEUndead","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 11 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon undead_unleashed:haunter ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVEUndead","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 12 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon slayersbeasts:irk ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingCommon RNG matches 13 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ias_spellbooks:summoned_mob_spirit ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVESpellcaster","PVEReferenceNew"],PersistenceRequired:1b}
