function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:krampus ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon evoker ~ ~ ~ {Tags:["PVEEnemy","PVERanged","PVEBoss"],CustomName:'{"text":"Storm Warlock","color":"dark_purple"}',CustomNameVisible:0b,PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_15
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_14
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_12
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
execute if predicate rb:chance_50 run function rb:pve/waves/pool_enemy_expansion_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_15
# RB_KNIGHTLY_REF_END
