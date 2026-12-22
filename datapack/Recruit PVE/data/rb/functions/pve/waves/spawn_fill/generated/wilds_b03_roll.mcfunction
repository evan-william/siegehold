# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillWildsB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillWildsB03 RNG 1
execute if score #FillWildsB03 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/wilds_b03_roll
