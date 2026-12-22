function rb:pve/waves/spawn_common
function rb:pve/waves/spawn_common
function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:skeleton_thrasher ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:dread_hound ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute if score #Wave PVE matches 38.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:fallen_chaos_knight ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon vindicator ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],CustomName:'{"text":"Axe Breaker","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cave_spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],CustomName:'{"text":"Poison Runner","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_03
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_02
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_03
# RB_KNIGHTLY_REF_END
