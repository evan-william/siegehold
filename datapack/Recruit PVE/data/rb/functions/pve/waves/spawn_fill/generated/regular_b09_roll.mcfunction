scoreboard players set #RouteRegularB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB09 RNG 2
execute if score #RouteRegularB09 RNG matches 5.. run function rb:pve/waves/spawn_fill/generated/regular_b09_roll
