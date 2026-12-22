scoreboard players set #RouteRegularB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB06 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB06 RNG 4
execute if score #RouteRegularB06 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/regular_b06_roll
