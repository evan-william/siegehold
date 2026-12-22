scoreboard players set #RouteRegularB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB02 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB02 RNG 4
execute if score #RouteRegularB02 RNG matches 9.. run function rb:pve/waves/spawn_fill/generated/regular_b02_roll
