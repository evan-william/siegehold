function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~ ~12 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~ ~12 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon mowziesmobs:frostmaw ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b,active:1b,alwaysActive:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_17
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_16
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_14
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
execute if predicate rb:chance_50 run function rb:pve/waves/pool_enemy_expansion_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_17
# RB_KNIGHTLY_REF_END
