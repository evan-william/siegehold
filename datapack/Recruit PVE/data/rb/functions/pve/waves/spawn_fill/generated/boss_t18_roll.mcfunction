scoreboard players set #RouteBossT18 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT18 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT18 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT18 RNG 4
execute if score #RouteBossT18 RNG matches 8.. run function rb:pve/waves/spawn_fill/generated/boss_t18_roll
