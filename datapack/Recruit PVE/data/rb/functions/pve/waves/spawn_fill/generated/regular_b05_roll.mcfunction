scoreboard players set #RouteRegularB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB05 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB05 RNG 8
execute if score #RouteRegularB05 RNG matches 13.. run function rb:pve/waves/spawn_fill/generated/regular_b05_roll
