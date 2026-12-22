# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillOpposingForceB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillOpposingForceB09 RNG 1
execute if score #FillOpposingForceB09 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/opposing_force_b09_roll
