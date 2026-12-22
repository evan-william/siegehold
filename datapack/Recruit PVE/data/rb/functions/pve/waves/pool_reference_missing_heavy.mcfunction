# Verified heavy living entities omitted from the older curated pools.
scoreboard players set #RefMissingHeavy RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RefMissingHeavy RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RefMissingHeavy RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RefMissingHeavy RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RefMissingHeavy RNG 8
execute if predicate rb:chance_50 run scoreboard players add #RefMissingHeavy RNG 16
execute if score #RefMissingHeavy RNG matches 19.. run function rb:pve/waves/pool_reference_missing_heavy
execute if score #RefMissingHeavy RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:chagrin_sentry ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:hinder ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:factory ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:faker ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:dispenser ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 6 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:crashager ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 7 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:twittollager ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 8 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:mob_spirit ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 9 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:illager_soul ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 10 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:spirit_hand ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 11 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:crocofang ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 12 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:absorber ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 13 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:preserver ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 14 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:eyesore ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 15 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:kaboomer ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 16 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon illageandspillage:trick_or_treat ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIllageSpillage","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 17 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ias_spellbooks:summoned_spirit_hand ~ ~ ~ {Tags:["PVEEnemy","PVEFlying","PVESpellcaster","PVEReferenceNew"],PersistenceRequired:1b}
execute if score #RefMissingHeavy RNG matches 18 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ias_spellbooks:extended_kaboomer_entity ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVESpellcaster","PVEReferenceNew"],PersistenceRequired:1b}
