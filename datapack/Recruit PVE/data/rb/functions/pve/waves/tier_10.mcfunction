function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:cockatrice ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_10
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_09
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_07
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_10
# RB_KNIGHTLY_REF_END
