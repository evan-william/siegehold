scoreboard players set #RouteBossT15 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT15 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT15 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT15 RNG 4
execute if score #RouteBossT15 RNG matches 6.. run function rb:pve/waves/spawn_fill/generated/boss_t15_roll
