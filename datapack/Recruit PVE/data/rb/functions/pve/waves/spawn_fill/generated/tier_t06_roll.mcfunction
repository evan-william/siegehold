scoreboard players set #RouteTierT06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT06 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT06 RNG 4
execute if score #RouteTierT06 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/tier_t06_roll
