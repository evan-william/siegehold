function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~ ~10 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:troll ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:fallen_chaos_knight ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_14
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_13
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_11
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
execute if predicate rb:chance_50 run function rb:pve/waves/pool_enemy_expansion_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_14
# RB_KNIGHTLY_REF_END
