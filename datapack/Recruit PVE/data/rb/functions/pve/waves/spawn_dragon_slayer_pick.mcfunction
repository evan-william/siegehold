scoreboard players set #DragonSlayerPick RNG 0
execute if predicate rb:chance_50 run scoreboard players set #DragonSlayerPick RNG 1
execute if score #DragonSlayerPick RNG matches 0 run function rb:pve/waves/spawn_ice_dragon_slayer
execute if score #DragonSlayerPick RNG matches 1 run function rb:pve/waves/spawn_fire_dragon_slayer
