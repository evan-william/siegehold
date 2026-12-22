scoreboard players set #RouteRegularB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB01 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB01 RNG 4
execute if score #RouteRegularB01 RNG matches 8.. run function rb:pve/waves/spawn_fill/generated/regular_b01_roll
