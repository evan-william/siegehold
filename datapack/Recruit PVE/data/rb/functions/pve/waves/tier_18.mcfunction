execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon iceandfire:hydra ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVESiege"],PersistenceRequired:1b}
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon wither_skeleton ~ ~ ~ {Tags:["PVEEnemy","PVESiege"],CustomName:'{"text":"Black Iron Knight","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b,HandItems:[{id:"magistuarmory:netherite_zweihander",Count:1b},{}],ArmorItems:[{id:"magistuarmory:maximilian_boots",Count:1b},{id:"magistuarmory:maximilian_leggings",Count:1b},{id:"magistuarmory:maximilian_chestplate",Count:1b},{id:"magistuarmory:maximilian_helmet",Count:1b}]}
# RB_REF_MOBS_START
function rb:pve/waves/pool_reference_tier_18
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_17
execute if predicate rb:chance_50 run function rb:pve/waves/pool_reference_tier_15
execute if predicate rb:chance_50 run function rb:pve/waves/pool_monster_plus_all
execute if predicate rb:chance_50 run function rb:pve/waves/pool_enemy_expansion_all
# RB_REF_MOBS_END
# RB_KNIGHTLY_REF_START
function rb:pve/waves/pool_reference_knightly_tier_18
# RB_KNIGHTLY_REF_END
