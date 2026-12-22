# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillWildsB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillWildsB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillWildsB05 RNG 2
execute if score #FillWildsB05 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/wilds_b05_roll
