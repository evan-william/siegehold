scoreboard players set #RouteRegularB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB03 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB03 RNG 4
execute if score #RouteRegularB03 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/regular_b03_roll
