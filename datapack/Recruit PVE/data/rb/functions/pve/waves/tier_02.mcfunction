function rb:pve/waves/spawn_common
execute if score #Wave PVE matches 7.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 8.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:decrepit_skeleton ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],PersistenceRequired:1b}
execute if score #Wave PVE matches 10.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:barrel_zombie ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_02
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_02
# RB_KNIGHTLY_REF_END
