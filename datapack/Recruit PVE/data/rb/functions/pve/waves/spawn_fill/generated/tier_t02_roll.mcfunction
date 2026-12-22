scoreboard players set #RouteTierT02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT02 RNG 1
execute if score #RouteTierT02 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/tier_t02_roll
