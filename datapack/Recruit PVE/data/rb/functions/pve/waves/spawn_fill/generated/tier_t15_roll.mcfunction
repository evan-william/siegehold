scoreboard players set #RouteTierT15 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT15 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT15 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT15 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RouteTierT15 RNG 8
execute if score #RouteTierT15 RNG matches 15.. run function rb:pve/waves/spawn_fill/generated/tier_t15_roll
