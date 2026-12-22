scoreboard players set #RouteRegularB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB04 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB04 RNG 4
execute if score #RouteRegularB04 RNG matches 9.. run function rb:pve/waves/spawn_fill/generated/regular_b04_roll
