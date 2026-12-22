# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillOpposingForceB08 RNG 1
execute if score #FillOpposingForceB08 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/opposing_force_b08_roll
