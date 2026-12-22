scoreboard players set #RouteTierT17 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT17 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT17 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT17 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT17 RNG 8
execute if score #RouteTierT17 RNG matches 16.. run function rb:pve/waves/spawn_fill/generated/tier_t17_roll
