scoreboard players set #RouteTierT11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT11 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT11 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT11 RNG 8
execute if score #RouteTierT11 RNG matches 12.. run function rb:pve/waves/spawn_fill/generated/tier_t11_roll
