# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillOpposingForceB11 RNG 1
execute if score #FillOpposingForceB11 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/opposing_force_b11_roll
