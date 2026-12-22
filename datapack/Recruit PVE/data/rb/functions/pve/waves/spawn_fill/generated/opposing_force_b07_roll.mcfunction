# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillOpposingForceB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillOpposingForceB07 RNG 1
execute if score #FillOpposingForceB07 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/opposing_force_b07_roll
