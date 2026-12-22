scoreboard players set #RouteBossT14 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT14 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT14 RNG 2
execute if score #RouteBossT14 RNG matches 5.. run function rb:pve/waves/spawn_fill/generated/boss_t14_roll
