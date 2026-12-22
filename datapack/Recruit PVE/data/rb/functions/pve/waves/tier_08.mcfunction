function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:fallen_chaos_knight ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:deathworm ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon ravager ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],CustomName:'{"text":"Siege Ravager","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:krampus ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:fire_dragon ~ ~10 ~ {Tags:["PVEFreshDragon","PVEEnemy","PVEBoss","PVEFlying"],PersistenceRequired:1b,AgeTicks:1200000}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cyclops ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_08
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_07
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_05
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_08
# RB_KNIGHTLY_REF_END
