scoreboard players set #RouteTierT07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT07 RNG 4
execute if score #RouteTierT07 RNG matches 8.. run function rb:pve/waves/spawn_fill/generated/tier_t07_roll
