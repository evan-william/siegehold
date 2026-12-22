scoreboard players set #RouteRegularB14 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteRegularB14 RNG 1
execute if score #RouteRegularB14 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/regular_b14_roll
