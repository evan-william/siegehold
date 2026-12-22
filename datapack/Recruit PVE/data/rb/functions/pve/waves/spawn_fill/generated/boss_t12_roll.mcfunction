scoreboard players set #RouteBossT12 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT12 RNG 1
execute if score #RouteBossT12 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/boss_t12_roll
