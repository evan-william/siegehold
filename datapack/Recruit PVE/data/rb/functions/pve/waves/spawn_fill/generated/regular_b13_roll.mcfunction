scoreboard players set #RouteRegularB13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB13 RNG 2
execute if score #RouteRegularB13 RNG matches 5.. run function rb:pve/waves/spawn_fill/generated/regular_b13_roll
