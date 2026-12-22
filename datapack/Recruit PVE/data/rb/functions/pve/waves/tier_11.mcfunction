function rb:pve/waves/spawn_common
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon wither_skeleton ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],CustomName:'{"text":"Wither Knight","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b,HandItems:[{id:"magistuarmory:netherite_lochaberaxe",Count:1b},{}],ArmorItems:[{id:"magistuarmory:knight_boots",Count:1b},{id:"magistuarmory:knight_leggings",Count:1b},{id:"magistuarmory:knight_chestplate",Count:1b},{id:"magistuarmory:greathelm",Count:1b}]}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:dread_knight ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon born_in_chaos_v1:krampus ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_11
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_10
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_08
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_11
# RB_KNIGHTLY_REF_END
