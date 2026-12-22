scoreboard players set #RouteBossT16 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT16 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT16 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT16 RNG 4
execute if score #RouteBossT16 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/boss_t16_roll
