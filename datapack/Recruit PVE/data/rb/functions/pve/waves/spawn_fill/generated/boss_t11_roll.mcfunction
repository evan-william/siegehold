scoreboard players set #RouteBossT11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteBossT11 RNG 1
execute if score #RouteBossT11 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/boss_t11_roll
