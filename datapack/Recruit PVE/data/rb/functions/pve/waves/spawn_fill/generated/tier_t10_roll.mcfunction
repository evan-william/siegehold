scoreboard players set #RouteTierT10 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT10 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT10 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT10 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT10 RNG 8
execute if score #RouteTierT10 RNG matches 11.. run function rb:pve/waves/spawn_fill/generated/tier_t10_roll
