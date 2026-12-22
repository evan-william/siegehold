execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:ice_spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:spiritof_chaos ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:fallen_chaos_knight ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_thrall ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_ghoul ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:troll ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_05
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_04
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_05
# RB_KNIGHTLY_REF_END
