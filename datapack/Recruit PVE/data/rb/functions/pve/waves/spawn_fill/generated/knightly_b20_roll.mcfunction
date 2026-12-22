# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillKnightlyB20 RNG 1
execute if score #FillKnightlyB20 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/knightly_b20_roll
