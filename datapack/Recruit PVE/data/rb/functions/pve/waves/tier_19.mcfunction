execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~ ~14 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:ice_dragon ~ ~14 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:lightning_dragon ~ ~14 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_19
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_18
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_16
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
execute if predicate rb:chance_50 run function rb:pve/waves/pool_enemy_expansion_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_19
# RB_KNIGHTLY_REF_END
