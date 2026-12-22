scoreboard players set #RouteRegularB08 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB08 RNG 1
execute if score #RouteRegularB08 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/regular_b08_roll
