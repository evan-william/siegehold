scoreboard players set #RouteTierT13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT13 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT13 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT13 RNG 8
execute if score #RouteTierT13 RNG matches 13.. run function rb:pve/waves/spawn_fill/generated/tier_t13_roll
