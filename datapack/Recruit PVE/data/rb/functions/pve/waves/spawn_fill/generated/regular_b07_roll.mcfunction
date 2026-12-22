scoreboard players set #RouteRegularB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB07 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB07 RNG 8
execute if score #RouteRegularB07 RNG matches 16.. run function rb:pve/waves/spawn_fill/generated/regular_b07_roll
