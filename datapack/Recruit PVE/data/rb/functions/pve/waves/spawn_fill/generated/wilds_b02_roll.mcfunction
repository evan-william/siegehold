# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillWildsB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillWildsB02 RNG 1
execute if score #FillWildsB02 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/wilds_b02_roll
