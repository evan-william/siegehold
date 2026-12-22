function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_soldier ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:myrmex_sentinel ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon mowziesmobs:ferrous_wroughtnaut ~ ~ ~ {Tags:["PVEEnemy","PVESiege","PVEBoss"],PersistenceRequired:1b,active:1b,alwaysActive:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_12
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_11
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_09
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_12
# RB_KNIGHTLY_REF_END
