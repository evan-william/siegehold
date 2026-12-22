# Verified boss-class living entities omitted from the older curated pools.
scoreboard players set #RefMissingRare RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RefMissingRare RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RefMissingRare RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RefMissingRare RNG 4
execute if score #RefMissingRare RNG matches 8.. run function rb:pve/waves/pool_reference_missing_rare
execute if score #RefMissingRare RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:magispeller ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingRare RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:spiritcaller ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingRare RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:freakager ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingRare RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:ragno ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingRare RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_queen ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVESiege","PVEIceFire","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingRare RNG matches 6 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ias_spellbooks:summoned_ragno ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVESpellcaster","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingRare RNG matches 7 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ias_spellbooks:summoned_chagrin_sentry ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVERare","PVERanged","PVESpellcaster","PVEReferenceNew"],PersistenceRequired:1b}
