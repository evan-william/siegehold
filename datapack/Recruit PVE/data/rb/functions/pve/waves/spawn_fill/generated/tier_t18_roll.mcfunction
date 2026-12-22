scoreboard players set #RouteTierT18 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT18 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT18 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT18 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT18 RNG 8
execute if score #RouteTierT18 RNG matches 17.. run function rb:pve/waves/spawn_fill/generated/tier_t18_roll
