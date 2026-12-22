scoreboard players set #RouteTierT05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT05 RNG 4
execute if score #RouteTierT05 RNG matches 6.. run function rb:pve/waves/spawn_fill/generated/tier_t05_roll
