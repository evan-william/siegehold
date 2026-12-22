scoreboard players set #RouteTierT20 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT20 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT20 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT20 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT20 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT20 RNG 16
execute if score #RouteTierT20 RNG matches 19.. run function rb:pve/waves/spawn_fill/generated/tier_t20_roll
