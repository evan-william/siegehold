scoreboard players set #RouteRegularB11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB11 RNG 2
execute if score #RouteRegularB11 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/regular_b11_roll
