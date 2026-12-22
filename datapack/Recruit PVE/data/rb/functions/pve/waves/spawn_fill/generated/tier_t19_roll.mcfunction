scoreboard players set #RouteTierT19 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT19 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT19 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT19 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT19 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT19 RNG 16
execute if score #RouteTierT19 RNG matches 18.. run function rb:pve/waves/spawn_fill/generated/tier_t19_roll
