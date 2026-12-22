scoreboard players set #RouteTierT12 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT12 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT12 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT12 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT12 RNG 8
execute if score #RouteTierT12 RNG matches 12.. run function rb:pve/waves/spawn_fill/generated/tier_t12_roll
