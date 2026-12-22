scoreboard players set #RouteTierT03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT03 RNG 2
execute if score #RouteTierT03 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/tier_t03_roll
