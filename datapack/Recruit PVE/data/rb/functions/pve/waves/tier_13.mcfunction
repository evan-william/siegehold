function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:stymphalian_bird ~ ~8 ~ {Tags:["PVEEnemy","PVEFlying","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon phantom ~ ~8 ~ {Tags:["PVEEnemy","PVEFlying"],CustomName:'{"text":"Siege Phantom","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hippogryph ~ ~6 ~ {Tags:["PVEEnemy","PVEFlying"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_13
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_12
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_10
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_13
# RB_KNIGHTLY_REF_END
