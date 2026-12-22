scoreboard players set #RouteBossT13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT13 RNG 2
execute if score #RouteBossT13 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/boss_t13_roll
