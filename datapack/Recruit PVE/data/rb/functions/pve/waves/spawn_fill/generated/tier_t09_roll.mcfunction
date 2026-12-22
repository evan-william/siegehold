scoreboard players set #RouteTierT09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT09 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT09 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT09 RNG 8
execute if score #RouteTierT09 RNG matches 10.. run function rb:pve/waves/spawn_fill/generated/tier_t09_roll
