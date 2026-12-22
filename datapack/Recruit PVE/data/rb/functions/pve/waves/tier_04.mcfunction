function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:pyromancer ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:scarlet_persecutor ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #Wave PVE matches 76.. at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon mowziesmobs:ferrous_wroughtnaut ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss"],PersistenceRequired:1b,active:1b,alwaysActive:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon evoker ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],CustomName:'{"text":"War Evoker","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ravager ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],CustomName:'{"text":"Gate Ravager","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_04
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_03
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_04
# RB_KNIGHTLY_REF_END
