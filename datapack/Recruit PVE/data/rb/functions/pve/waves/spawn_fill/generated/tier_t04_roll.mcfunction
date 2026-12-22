scoreboard players set #RouteTierT04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT04 RNG 2
execute if score #RouteTierT04 RNG matches 5.. run function rb:pve/waves/spawn_fill/generated/tier_t04_roll
