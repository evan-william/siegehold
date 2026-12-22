scoreboard players set #IronsSpellsPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #IronsSpellsPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #IronsSpellsPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #IronsSpellsPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #IronsSpellsPick RNG 8
execute if predicate rb:chance_50 run scoreboard players add #IronsSpellsPick RNG 16
execute if score #IronsSpellsPick RNG matches 24.. run function rb:pve/waves/pool_irons_spells_all
execute if score #IronsSpellsPick RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:wisp ~ ~8 ~ {Tags:["PVEEnemy","PVEFlying"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:spectral_steed ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:pyromancer ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_vex ~ ~8 ~ {Tags:["PVEEnemy","PVEFlying"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_zombie ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 6 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_skeleton ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 7 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_polar_bear ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 8 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:pyromancer ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 9 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cryomancer ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 10 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:necromancer ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 11 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:archevoker ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 12 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:apothecarist ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 13 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:citadel_keeper ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEBoss"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 14 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 15 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:archevoker ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 16 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:priest ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 17 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:archevoker ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 18 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:cultist ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 19 if score #Wave PVE matches 51.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:fire_boss ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEBoss"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 20 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_sword ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 21 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_claymore ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 22 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:summoned_rapier ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #IronsSpellsPick RNG matches 23 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
