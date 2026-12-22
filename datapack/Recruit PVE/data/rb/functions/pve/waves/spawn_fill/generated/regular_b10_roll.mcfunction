scoreboard players set #RouteRegularB10 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB10 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB10 RNG 2
execute if score #RouteRegularB10 RNG matches 5.. run function rb:pve/waves/spawn_fill/generated/regular_b10_roll
