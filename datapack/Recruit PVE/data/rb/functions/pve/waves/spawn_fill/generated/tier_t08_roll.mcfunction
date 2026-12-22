scoreboard players set #RouteTierT08 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT08 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT08 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT08 RNG 4
execute if score #RouteTierT08 RNG matches 9.. run function rb:pve/waves/spawn_fill/generated/tier_t08_roll
