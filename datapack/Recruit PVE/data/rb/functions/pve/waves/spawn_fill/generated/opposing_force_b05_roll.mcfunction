# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillOpposingForceB05 RNG 1
execute if score #FillOpposingForceB05 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/opposing_force_b05_roll
