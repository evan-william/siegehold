function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 2.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 3.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee"],CustomName:'{"text":"Wall Crawler","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #Wave PVE matches 4.. at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon stray ~ ~ ~ {Tags:["PVEEnemy","PVERanged"],CustomName:'{"text":"Frozen Archer","color":"aqua"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_01
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_01
# RB_KNIGHTLY_REF_END
