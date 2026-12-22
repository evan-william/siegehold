scoreboard players set #RouteTierT16 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT16 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT16 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT16 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT16 RNG 8
execute if score #RouteTierT16 RNG matches 15.. run function rb:pve/waves/spawn_fill/generated/tier_t16_roll
