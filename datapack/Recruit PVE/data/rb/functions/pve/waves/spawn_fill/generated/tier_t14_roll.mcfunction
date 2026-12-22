scoreboard players set #RouteTierT14 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT14 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT14 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT14 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT14 RNG 8
execute if score #RouteTierT14 RNG matches 14.. run function rb:pve/waves/spawn_fill/generated/tier_t14_roll
